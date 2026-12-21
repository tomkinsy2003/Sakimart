package com.example.data.repository

import com.example.data.local.CartItemEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.CustomerProfileEntity
import com.example.data.local.FavouriteEntity
import com.example.data.local.MarketplaceDao
import com.example.data.local.OrderEntity
import com.example.data.local.PlatformSettingEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.SeedData
import com.example.data.local.ShopEntity
import com.example.data.local.parseHistory
import com.example.data.local.serializeHistory
import com.example.data.model.OrderStatus
import com.example.data.model.OrderTimelineEntry
import com.example.data.model.ReportStatus
import com.example.data.model.ReportTargetType
import com.example.data.model.VerificationStatus
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Clean data-access boundary so this local Room implementation can later be
 * swapped for a Firebase Firestore / Cloud Storage implementation without
 * rewriting UI screens or ViewModels.
 */
interface MarketplaceRepository {
  val categories: Flow<List<CategoryEntity>>
  val shops: Flow<List<ShopEntity>>
  val products: Flow<List<ProductEntity>>
  val cartItems: Flow<List<CartItemEntity>>
  val favourites: Flow<List<FavouriteEntity>>
  val orders: Flow<List<OrderEntity>>
  val reviews: Flow<List<ReviewEntity>>
  val reports: Flow<List<ReportEntity>>
  val profile: Flow<CustomerProfileEntity?>
  val settings: Flow<PlatformSettingEntity?>

  suspend fun ensureSeeded()
  suspend fun resetDemoData()

  // Customer actions
  suspend fun setCartQuantity(productId: String, quantity: Int)
  suspend fun clearCart()
  suspend fun toggleFavourite(productId: String, currentlyFavourite: Boolean)
  suspend fun placeOrders(newOrders: List<OrderEntity>)
  suspend fun submitReview(order: OrderEntity, rating: Int, comment: String, reviewerName: String)
  suspend fun submitReport(targetType: ReportTargetType, targetId: String, targetName: String, reason: String, details: String)
  suspend fun saveProfile(profile: CustomerProfileEntity)

  // Merchant actions
  suspend fun upsertShop(shop: ShopEntity)
  suspend fun upsertProduct(product: ProductEntity)
  suspend fun deleteProduct(productId: String)
  suspend fun updateOrderStatus(order: OrderEntity, newStatus: OrderStatus, note: String)

  // Admin actions
  suspend fun setShopApproval(shop: ShopEntity, approved: Boolean, suspended: Boolean, status: VerificationStatus)
  suspend fun toggleProductHidden(product: ProductEntity, hidden: Boolean)
  suspend fun updateReportStatus(report: ReportEntity, status: ReportStatus)
  suspend fun toggleCategoryEnabled(category: CategoryEntity, enabled: Boolean)
  suspend fun saveSettings(settings: PlatformSettingEntity)
}

class LocalMarketplaceRepository(
  private val dao: MarketplaceDao,
) : MarketplaceRepository {
  override val categories = dao.observeCategories()
  override val shops = dao.observeShops()
  override val products = dao.observeProducts()
  override val cartItems = dao.observeCart()
  override val favourites = dao.observeFavourites()
  override val orders = dao.observeOrders()
  override val reviews = dao.observeReviews()
  override val reports = dao.observeReports()
  override val profile = dao.observeProfile()
  override val settings = dao.observeSettings()

  override suspend fun ensureSeeded() {
    if (dao.countCategories() == 0) {
      seedAll()
    }
  }

  override suspend fun resetDemoData() {
    dao.clearCart()
    dao.clearFavourites()
    dao.clearOrders()
    dao.clearReviews()
    dao.clearReports()
    dao.clearProducts()
    dao.clearShops()
    dao.clearCategories()
    seedAll()
  }

  private suspend fun seedAll() {
    dao.insertCategories(SeedData.categories)
    dao.insertShops(SeedData.shops)
    dao.insertProducts(SeedData.products)
    dao.insertOrders(SeedData.orders)
    dao.insertReviews(SeedData.reviews)
    dao.upsertProfile(SeedData.defaultProfile)
    dao.upsertSettings(SeedData.defaultSettings)
  }

  override suspend fun setCartQuantity(productId: String, quantity: Int) {
    if (quantity <= 0) {
      dao.removeCartItem(productId)
    } else {
      dao.upsertCartItem(CartItemEntity(productId = productId, quantity = quantity))
    }
  }

  override suspend fun clearCart() = dao.clearCart()

  override suspend fun toggleFavourite(productId: String, currentlyFavourite: Boolean) {
    if (currentlyFavourite) {
      dao.removeFavourite(productId)
    } else {
      dao.addFavourite(FavouriteEntity(productId = productId))
    }
  }

  override suspend fun placeOrders(newOrders: List<OrderEntity>) {
    dao.insertOrders(newOrders)
    dao.clearCart()
  }

  override suspend fun submitReview(
    order: OrderEntity,
    rating: Int,
    comment: String,
    reviewerName: String,
  ) {
    val review = ReviewEntity(
      id = "rev_${UUID.randomUUID().toString().take(8)}",
      productId = order.productId,
      shopId = order.shopId,
      orderId = order.id,
      reviewerName = reviewerName.ifBlank { "Verified Buyer" },
      rating = rating.coerceIn(1, 5),
      comment = comment.trim(),
      isDemoSeed = false,
      createdAt = System.currentTimeMillis(),
    )
    dao.insertReview(review)
    dao.updateOrder(order.copy(hasReviewed = true))
  }

  override suspend fun submitReport(
    targetType: ReportTargetType,
    targetId: String,
    targetName: String,
    reason: String,
    details: String,
  ) {
    val report = ReportEntity(
      id = "rep_${UUID.randomUUID().toString().take(8)}",
      targetType = targetType.name,
      targetId = targetId,
      targetName = targetName,
      reason = reason,
      details = details.trim(),
      status = ReportStatus.OPEN.name,
      createdAt = System.currentTimeMillis(),
    )
    dao.insertReport(report)
  }

  override suspend fun saveProfile(profile: CustomerProfileEntity) {
    dao.upsertProfile(profile)
  }

  override suspend fun upsertShop(shop: ShopEntity) {
    dao.insertShop(shop)
  }

  override suspend fun upsertProduct(product: ProductEntity) {
    dao.insertProduct(product)
  }

  override suspend fun deleteProduct(productId: String) {
    dao.deleteProductById(productId)
    dao.removeCartItem(productId)
    dao.removeFavourite(productId)
  }

  override suspend fun updateOrderStatus(order: OrderEntity, newStatus: OrderStatus, note: String) {
    val history = parseHistory(order.statusHistorySerialized).toMutableList()
    history.add(
      OrderTimelineEntry(
        status = newStatus,
        note = note.ifBlank { "Status updated to ${newStatus.label}" },
        timestamp = System.currentTimeMillis(),
      ),
    )
    dao.updateOrder(
      order.copy(
        status = newStatus.name,
        statusHistorySerialized = serializeHistory(history),
      ),
    )
  }

  override suspend fun setShopApproval(
    shop: ShopEntity,
    approved: Boolean,
    suspended: Boolean,
    status: VerificationStatus,
  ) {
    dao.updateShop(
      shop.copy(
        isApproved = approved,
        isSuspended = suspended,
        verificationStatus = status.name,
      ),
    )
  }

  override suspend fun toggleProductHidden(product: ProductEntity, hidden: Boolean) {
    dao.updateProduct(product.copy(isHiddenByAdmin = hidden))
  }

  override suspend fun updateReportStatus(report: ReportEntity, status: ReportStatus) {
    dao.updateReport(report.copy(status = status.name))
  }

  override suspend fun toggleCategoryEnabled(category: CategoryEntity, enabled: Boolean) {
    dao.updateCategory(category.copy(isEnabled = enabled))
  }

  override suspend fun saveSettings(settings: PlatformSettingEntity) {
    dao.upsertSettings(settings)
  }
}
