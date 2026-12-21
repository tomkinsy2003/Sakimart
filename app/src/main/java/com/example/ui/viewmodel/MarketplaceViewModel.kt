package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CartItemEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.CustomerProfileEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PlatformSettingEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.ShopEntity
import com.example.data.local.SeedData
import com.example.data.local.serializeHistory
import com.example.data.model.DeliveryOption
import com.example.data.model.OrderStatus
import com.example.data.model.OrderTimelineEntry
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCondition
import com.example.data.model.ReportStatus
import com.example.data.model.ReportTargetType
import com.example.data.model.SakiLocations
import com.example.data.model.SearchFilters
import com.example.data.model.SortOption
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EnrichedProduct(
  val product: ProductEntity,
  val shop: ShopEntity,
  val category: CategoryEntity?,
  val avgRating: Float?,
  val reviewCount: Int,
  val compareOfferCount: Int,
  val lowestComparePrice: Long,
  val isFavourite: Boolean,
)

data class EnrichedCartLine(
  val item: CartItemEntity,
  val product: ProductEntity,
  val shop: ShopEntity,
  val lineTotal: Long,
)

data class MarketplaceUiState(
  val isLoading: Boolean = true,
  val categories: List<CategoryEntity> = emptyList(),
  val allShops: List<ShopEntity> = emptyList(),
  val allProducts: List<ProductEntity> = emptyList(),
  val enrichedProducts: List<EnrichedProduct> = emptyList(),
  val cartLines: List<EnrichedCartLine> = emptyList(),
  val favourites: Set<String> = emptySet(),
  val orders: List<OrderEntity> = emptyList(),
  val reviews: List<ReviewEntity> = emptyList(),
  val reports: List<ReportEntity> = emptyList(),
  val profile: CustomerProfileEntity = SeedData.defaultProfile,
  val settings: PlatformSettingEntity = SeedData.defaultSettings,
  val selectedLocation: String = SakiLocations.ALL_TOWN,
  val filters: SearchFilters = SearchFilters(),
  val filteredProducts: List<EnrichedProduct> = emptyList(),
  val demoBannerDismissed: Boolean = false,
) {
  val cartItemCount: Int get() = cartLines.sumOf { it.item.quantity }
  val cartSubtotal: Long get() = cartLines.sumOf { it.lineTotal }
  val visibleShops: List<ShopEntity> get() = allShops.filter { !it.isSuspended }
  val activeCategories: List<CategoryEntity> get() = categories.filter { it.isEnabled }
  val activeRole: UserRole
    get() = runCatching { UserRole.valueOf(profile.activeRole) }.getOrDefault(UserRole.CUSTOMER)
  val openReportsCount: Int get() = reports.count { it.status == ReportStatus.OPEN.name }
  val pendingShopsCount: Int
    get() = allShops.count { !it.isApproved && !it.isSuspended }

  fun shopRating(shopId: String): Pair<Float?, Int> {
    val list = reviews.filter { it.shopId == shopId }
    if (list.isEmpty()) return null to 0
    return (list.map { it.rating }.average().toFloat()) to list.size
  }

  fun compareGroupFor(product: ProductEntity): List<EnrichedProduct> {
    val key = product.compareGroupKey.ifBlank { return emptyList() }
    return enrichedProducts
      .filter { it.product.compareGroupKey == key }
      .sortedBy { it.product.priceNgn }
  }
}

private data class LocalControls(
  val selectedLocation: String = SakiLocations.ALL_TOWN,
  val filters: SearchFilters = SearchFilters(),
  val demoBannerDismissed: Boolean = false,
)

class MarketplaceViewModel(
  private val repository: MarketplaceRepository,
) : ViewModel() {

  private val controls = MutableStateFlow(LocalControls())
  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages = _messages.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
  }

  private val coreDataFlow = combine(
    repository.categories,
    repository.shops,
    repository.products,
    repository.cartItems,
    repository.favourites,
  ) { categories, shops, products, cart, favs ->
    CoreBundle(categories, shops, products, cart, favs.map { it.productId }.toSet())
  }

  private val secondaryDataFlow = combine(
    repository.orders,
    repository.reviews,
    repository.reports,
    repository.profile,
    repository.settings,
  ) { orders, reviews, reports, profile, settings ->
    SecondaryBundle(orders, reviews, reports, profile ?: SeedData.defaultProfile, settings ?: SeedData.defaultSettings)
  }

  val uiState: StateFlow<MarketplaceUiState> = combine(
    coreDataFlow,
    secondaryDataFlow,
    controls,
  ) { core, secondary, ctrl ->
    val shopMap = core.shops.associateBy { it.id }
    val catMap = core.categories.associateBy { it.id }
    val visibleProducts = core.products.filter { prod ->
      val shop = shopMap[prod.shopId]
      val cat = catMap[prod.categoryId]
      !prod.isHiddenByAdmin && shop != null && !shop.isSuspended && (cat == null || cat.isEnabled)
    }

    val compareGroups = visibleProducts.groupBy { it.compareGroupKey }

    val enriched = visibleProducts.mapNotNull { prod ->
      val shop = shopMap[prod.shopId] ?: return@mapNotNull null
      val prodReviews = secondary.reviews.filter { it.productId == prod.id }
      val avg = if (prodReviews.isEmpty()) null else prodReviews.map { it.rating }.average().toFloat()
      val group = compareGroups[prod.compareGroupKey].orEmpty()
      val lowestPrice = group.minOfOrNull { it.priceNgn } ?: prod.priceNgn
      EnrichedProduct(
        product = prod,
        shop = shop,
        category = catMap[prod.categoryId],
        avgRating = avg,
        reviewCount = prodReviews.size,
        compareOfferCount = group.size,
        lowestComparePrice = lowestPrice,
        isFavourite = prod.id in core.favourites,
      )
    }

    val cartLines = core.cart.mapNotNull { item ->
      val prod = core.products.find { it.id == item.productId } ?: return@mapNotNull null
      val shop = shopMap[prod.shopId] ?: return@mapNotNull null
      EnrichedCartLine(
        item = item,
        product = prod,
        shop = shop,
        lineTotal = prod.priceNgn * item.quantity,
      )
    }

    val filtered = applyFilters(enriched, ctrl.filters, ctrl.selectedLocation)

    MarketplaceUiState(
      isLoading = false,
      categories = core.categories,
      allShops = core.shops,
      allProducts = core.products,
      enrichedProducts = enriched,
      cartLines = cartLines,
      favourites = core.favourites,
      orders = secondary.orders,
      reviews = secondary.reviews,
      reports = secondary.reports,
      profile = secondary.profile,
      settings = secondary.settings,
      selectedLocation = ctrl.selectedLocation,
      filters = ctrl.filters,
      filteredProducts = filtered,
      demoBannerDismissed = ctrl.demoBannerDismissed,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = MarketplaceUiState(isLoading = true),
  )

  private fun applyFilters(
    items: List<EnrichedProduct>,
    filters: SearchFilters,
    globalLocation: String,
  ): List<EnrichedProduct> {
    val q = filters.query.trim().lowercase()
    val effectiveArea = filters.neighbourhood
      ?: globalLocation.takeIf { it != SakiLocations.ALL_TOWN }

    val matching = items.filter { ep ->
      val matchesQuery = q.isEmpty() ||
        ep.product.name.lowercase().contains(q) ||
        ep.product.specs.lowercase().contains(q) ||
        ep.product.description.lowercase().contains(q) ||
        ep.shop.name.lowercase().contains(q) ||
        ep.shop.neighbourhood.lowercase().contains(q) ||
        (ep.category?.name?.lowercase()?.contains(q) == true)

      val matchesCat = filters.categoryId == null || ep.product.categoryId == filters.categoryId
      val matchesCond = filters.condition == null || ep.product.condition == filters.condition.name
      val matchesArea = effectiveArea == null || ep.shop.neighbourhood.equals(effectiveArea, ignoreCase = true)
      val matchesShop = filters.shopId == null || ep.shop.id == filters.shopId
      val matchesStock = !filters.inStockOnly || ep.product.stockCount > 0
      val matchesPrice = filters.maxPriceNgn == null || ep.product.priceNgn <= filters.maxPriceNgn
      val matchesRating = filters.minRating <= 0f || ((ep.avgRating ?: 0f) >= filters.minRating)

      matchesQuery && matchesCat && matchesCond && matchesArea && matchesShop &&
        matchesStock && matchesPrice && matchesRating
    }

    return when (filters.sortOption) {
      SortOption.POPULAR -> matching.sortedByDescending { it.product.popularityScore }
      SortOption.LOWEST_PRICE -> matching.sortedBy { it.product.priceNgn }
      SortOption.HIGHEST_PRICE -> matching.sortedByDescending { it.product.priceNgn }
      SortOption.NEWEST -> matching.sortedByDescending { it.product.createdAt }
    }
  }

  // Controls
  fun selectLocation(area: String) {
    controls.update { it.copy(selectedLocation = area) }
  }

  fun dismissDemoBanner() {
    controls.update { it.copy(demoBannerDismissed = true) }
  }

  fun updateQuery(query: String) {
    controls.update { it.copy(filters = it.filters.copy(query = query)) }
  }

  fun updateFilters(filters: SearchFilters) {
    controls.update { it.copy(filters = filters) }
  }

  fun openCategoryInSearch(categoryId: String) {
    controls.update {
      it.copy(
        filters = SearchFilters(
          query = "",
          categoryId = categoryId,
          sortOption = SortOption.POPULAR,
        ),
      )
    }
  }

  fun resetFilters() {
    controls.update { it.copy(filters = SearchFilters(query = it.filters.query)) }
  }

  // Customer actions
  fun addToCart(product: ProductEntity, delta: Int = 1) {
    if (product.stockCount <= 0 && delta > 0) {
      _messages.tryEmit("This listing is currently out of stock.")
      return
    }
    viewModelScope.launch {
      val currentQty = uiState.value.cartLines.find { it.product.id == product.id }?.item?.quantity ?: 0
      val next = (currentQty + delta).coerceAtMost(product.stockCount.coerceAtLeast(1))
      repository.setCartQuantity(product.id, next)
      if (delta > 0 && currentQty == 0) {
        _messages.tryEmit("Added to cart")
      }
    }
  }

  fun setCartQty(productId: String, qty: Int) {
    viewModelScope.launch {
      val maxStock = uiState.value.allProducts.find { it.id == productId }?.stockCount ?: 99
      repository.setCartQuantity(productId, qty.coerceAtMost(maxStock.coerceAtLeast(1)))
    }
  }

  fun removeFromCart(productId: String) {
    viewModelScope.launch {
      repository.setCartQuantity(productId, 0)
      _messages.tryEmit("Item removed from cart")
    }
  }

  fun toggleFavourite(productId: String) {
    val isFav = productId in uiState.value.favourites
    viewModelScope.launch {
      repository.toggleFavourite(productId, isFav)
      _messages.tryEmit(if (isFav) "Removed from favourites" else "Saved to favourites")
    }
  }

  fun submitCheckout(
    customerName: String,
    customerPhone: String,
    neighbourhood: String,
    landmark: String,
    deliveryOption: DeliveryOption,
    paymentMethod: PaymentMethod,
    note: String,
    onSuccess: () -> Unit,
  ) {
    val lines = uiState.value.cartLines
    if (lines.isEmpty()) {
      _messages.tryEmit("Your cart is empty.")
      return
    }
    val now = System.currentTimeMillis()
    val orders = lines.mapIndexed { idx, line ->
      val code = "ORD-SK-${((now / 1000L) % 9000L + 1000L + idx)}"
      OrderEntity(
        id = code,
        shopId = line.shop.id,
        productId = line.product.id,
        productNameSnapshot = line.product.name,
        unitPriceSnapshot = line.product.priceNgn,
        quantity = line.item.quantity,
        totalNgn = line.lineTotal,
        deliveryOption = deliveryOption.name,
        paymentMethod = paymentMethod.name,
        customerName = customerName.trim(),
        customerPhone = customerPhone.trim(),
        customerNeighbourhood = neighbourhood,
        customerLandmark = landmark.trim(),
        note = note.trim(),
        status = OrderStatus.PENDING.name,
        statusHistorySerialized = serializeHistory(
          listOf(
            OrderTimelineEntry(
              OrderStatus.PENDING,
              "Order sent to ${line.shop.name} (${paymentMethod.label})",
              now,
            ),
          ),
        ),
        hasReviewed = false,
        isDemoData = true,
        createdAt = now + idx,
      )
    }

    viewModelScope.launch {
      repository.placeOrders(orders)
      repository.saveProfile(
        uiState.value.profile.copy(
          fullName = customerName.trim(),
          phone = customerPhone.trim(),
          neighbourhood = neighbourhood,
          landmark = landmark.trim(),
        ),
      )
      _messages.tryEmit("Placed ${orders.size} order(s). Confirm handoff details with seller.")
      onSuccess()
    }
  }

  fun submitReview(order: OrderEntity, rating: Int, comment: String) {
    if (order.status != OrderStatus.COMPLETED.name) {
      _messages.tryEmit("Reviews are only enabled for completed orders.")
      return
    }
    viewModelScope.launch {
      repository.submitReview(
        order = order,
        rating = rating,
        comment = comment,
        reviewerName = uiState.value.profile.fullName,
      )
      _messages.tryEmit("Verified purchase review saved.")
    }
  }

  fun submitReport(
    targetType: ReportTargetType,
    targetId: String,
    targetName: String,
    reason: String,
    details: String,
  ) {
    viewModelScope.launch {
      repository.submitReport(targetType, targetId, targetName, reason, details)
      _messages.tryEmit("Report submitted for admin review.")
    }
  }

  fun updateProfile(name: String, phone: String, neighbourhood: String, landmark: String) {
    viewModelScope.launch {
      repository.saveProfile(
        uiState.value.profile.copy(
          fullName = name.trim(),
          phone = phone.trim(),
          neighbourhood = neighbourhood,
          landmark = landmark.trim(),
        ),
      )
      _messages.tryEmit("Profile saved locally.")
    }
  }

  fun switchRole(role: UserRole) {
    viewModelScope.launch {
      repository.saveProfile(uiState.value.profile.copy(activeRole = role.name))
      _messages.tryEmit("Switched view to ${role.label} mode")
    }
  }

  fun switchActiveMerchantShop(shopId: String) {
    viewModelScope.launch {
      repository.saveProfile(uiState.value.profile.copy(activeMerchantShopId = shopId))
    }
  }

  fun resetDemoData() {
    viewModelScope.launch {
      repository.resetDemoData()
      controls.value = LocalControls()
      _messages.tryEmit("Local demonstration data reset.")
    }
  }

  // Merchant actions
  fun saveMerchantShop(shop: ShopEntity) {
    viewModelScope.launch {
      repository.upsertShop(shop)
      repository.saveProfile(uiState.value.profile.copy(activeMerchantShopId = shop.id))
      _messages.tryEmit("Shop profile saved.")
    }
  }

  fun registerNewShop(
    name: String,
    ownerName: String,
    neighbourhood: String,
    landmark: String,
    phone: String,
    description: String,
    hours: String,
    pickupAvailable: Boolean,
    deliveryAvailable: Boolean,
  ) {
    val requireApproval = uiState.value.settings.requireAdminApprovalForShops
    val id = "shop_${UUID.randomUUID().toString().take(8)}"
    val shop = ShopEntity(
      id = id,
      name = name.trim(),
      ownerName = ownerName.trim(),
      neighbourhood = neighbourhood,
      landmark = landmark.trim(),
      phone = phone.trim(),
      whatsapp = phone.trim(),
      description = description.trim(),
      openingHours = hours.trim().ifBlank { "Mon–Sat, 9:00 AM – 6:00 PM" },
      pickupAvailable = pickupAvailable,
      deliveryAvailable = deliveryAvailable,
      deliveryNote = if (deliveryAvailable) "Confirm rider fee with seller before dispatch." else "Pickup only.",
      verificationStatus = if (requireApproval) VerificationStatus.PENDING.name else VerificationStatus.DEMO_VERIFIED.name,
      isApproved = !requireApproval,
      isSuspended = false,
      avatarColorHex = 0xFF0F5C45,
      isDemoData = true,
      createdAt = System.currentTimeMillis(),
    )
    saveMerchantShop(shop)
  }

  fun saveProduct(
    existingId: String?,
    shopId: String,
    categoryId: String,
    name: String,
    compareKey: String,
    specs: String,
    description: String,
    condition: ProductCondition,
    priceNgn: Long,
    stockCount: Int,
    visualKey: String,
    isSpecialOffer: Boolean,
  ) {
    val cleanGroup = compareKey.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
      .ifBlank { name.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_') }
    val product = ProductEntity(
      id = existingId ?: "prod_${UUID.randomUUID().toString().take(8)}",
      shopId = shopId,
      categoryId = categoryId,
      name = name.trim(),
      compareGroupKey = cleanGroup,
      specs = specs.trim(),
      description = description.trim(),
      condition = condition.name,
      priceNgn = priceNgn.coerceAtLeast(100),
      originalPriceNgn = null,
      stockCount = stockCount.coerceAtLeast(0),
      visualKey = visualKey.ifBlank { categoryId },
      popularityScore = 70,
      isSpecialOffer = isSpecialOffer,
      isHiddenByAdmin = false,
      isDemoData = true,
      createdAt = System.currentTimeMillis(),
    )
    viewModelScope.launch {
      repository.upsertProduct(product)
      _messages.tryEmit(if (existingId == null) "Product listed." else "Product updated.")
    }
  }

  fun deleteProduct(productId: String) {
    viewModelScope.launch {
      repository.deleteProduct(productId)
      _messages.tryEmit("Listing removed.")
    }
  }

  fun updateOrderStatus(order: OrderEntity, status: OrderStatus, note: String = "") {
    viewModelScope.launch {
      repository.updateOrderStatus(order, status, note)
      _messages.tryEmit("Order ${order.id} marked ${status.label}.")
    }
  }

  // Admin actions
  fun approveShop(shop: ShopEntity) {
    viewModelScope.launch {
      repository.setShopApproval(shop, approved = true, suspended = false, status = VerificationStatus.DEMO_VERIFIED)
      _messages.tryEmit("${shop.name} approved (demo verified).")
    }
  }

  fun suspendShop(shop: ShopEntity) {
    val nextSuspended = !shop.isSuspended
    viewModelScope.launch {
      repository.setShopApproval(
        shop = shop,
        approved = if (nextSuspended) false else true,
        suspended = nextSuspended,
        status = if (nextSuspended) VerificationStatus.SUSPENDED else VerificationStatus.DEMO_VERIFIED,
      )
      _messages.tryEmit(if (nextSuspended) "${shop.name} suspended." else "${shop.name} reinstated.")
    }
  }

  fun toggleProductHidden(product: ProductEntity) {
    viewModelScope.launch {
      repository.toggleProductHidden(product, !product.isHiddenByAdmin)
      _messages.tryEmit(if (product.isHiddenByAdmin) "Listing restored." else "Listing hidden from buyers.")
    }
  }

  fun updateReportStatus(report: ReportEntity, status: ReportStatus) {
    viewModelScope.launch {
      repository.updateReportStatus(report, status)
      _messages.tryEmit("Report marked ${status.label}.")
    }
  }

  fun toggleCategory(category: CategoryEntity) {
    viewModelScope.launch {
      repository.toggleCategoryEnabled(category, !category.isEnabled)
      _messages.tryEmit("${category.shortName} ${if (category.isEnabled) "hidden" else "enabled"}.")
    }
  }

  fun saveSettings(settings: PlatformSettingEntity) {
    viewModelScope.launch {
      repository.saveSettings(settings)
      _messages.tryEmit("Platform settings updated.")
    }
  }

  private data class CoreBundle(
    val categories: List<CategoryEntity>,
    val shops: List<ShopEntity>,
    val products: List<ProductEntity>,
    val cart: List<CartItemEntity>,
    val favourites: Set<String>,
  )

  private data class SecondaryBundle(
    val orders: List<OrderEntity>,
    val reviews: List<ReviewEntity>,
    val reports: List<ReportEntity>,
    val profile: CustomerProfileEntity,
    val settings: PlatformSettingEntity,
  )
}

class MarketplaceViewModelFactory(
  private val repository: MarketplaceRepository,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(MarketplaceViewModel::class.java)) {
      return MarketplaceViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
