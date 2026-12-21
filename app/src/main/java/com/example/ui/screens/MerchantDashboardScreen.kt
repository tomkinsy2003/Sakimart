package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.OrderEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ShopEntity
import com.example.data.model.FormatUtils
import com.example.data.model.OrderStatus
import com.example.data.model.ProductCondition
import com.example.data.model.SakiLocations
import com.example.ui.components.ConditionBadge
import com.example.ui.components.ProductVisual
import com.example.ui.components.ShopAvatar
import com.example.ui.components.VerificationChip
import com.example.ui.theme.DangerRed
import com.example.ui.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantDashboardScreen(
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onSwitchShop: (String) -> Unit,
  onSaveShop: (ShopEntity) -> Unit,
  onRegisterShop: (String, String, String, String, String, String, String, Boolean, Boolean) -> Unit,
  onSaveProduct: (String?, String, String, String, String, String, String, ProductCondition, Long, Int, String, Boolean) -> Unit,
  onDeleteProduct: (String) -> Unit,
  onUpdateOrderStatus: (OrderEntity, OrderStatus, String) -> Unit,
) {
  var selectedTab by remember { mutableStateOf("Products") }
  var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
  var showAddProduct by remember { mutableStateOf(false) }
  var showRegisterShop by remember { mutableStateOf(false) }
  var showEditShop by remember { mutableStateOf(false) }

  val activeShop = state.allShops.find { it.id == state.profile.activeMerchantShopId } ?: state.allShops.firstOrNull()
  val shopProducts = remember(state.allProducts, activeShop?.id) {
    state.allProducts.filter { it.shopId == activeShop?.id }
  }
  val shopOrders = remember(state.orders, activeShop?.id) {
    state.orders.filter { it.shopId == activeShop?.id }
  }
  val completedSales = shopOrders.filter { it.status == OrderStatus.COMPLETED.name }.sumOf { it.totalNgn }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Merchant Console", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          TextButton(onClick = { showRegisterShop = true }) {
            Text("+ Shop")
          }
        },
      )
    },
    floatingActionButton = {
      if (selectedTab == "Products" && activeShop != null) {
        FloatingActionButton(
          onClick = {
            editingProduct = null
            showAddProduct = true
          },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = Color.White,
          modifier = Modifier.testTag("merchant_add_product_fab"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "Add product")
        }
      }
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Switch between demo shops
      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(state.allShops, key = { it.id }) { s ->
            FilterChip(
              selected = activeShop?.id == s.id,
              onClick = { onSwitchShop(s.id) },
              label = { Text(s.name.removeSuffix(" (Demo)")) },
            )
          }
        }
      }

      if (activeShop != null) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShopAvatar(name = activeShop.name, colorHex = activeShop.avatarColorHex, size = 46.dp)
                Column(modifier = Modifier.weight(1f)) {
                  Text(activeShop.name, style = MaterialTheme.typography.titleMedium)
                  Text("${activeShop.neighbourhood} • ${activeShop.landmark}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { showEditShop = true }) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit shop profile")
                }
              }
              VerificationChip(statusName = activeShop.verificationStatus, isDemoData = activeShop.isDemoData)
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatPill("Listings", "${shopProducts.size}", Modifier.weight(1f))
                StatPill("Orders", "${shopOrders.size}", Modifier.weight(1f))
                StatPill("Completed", FormatUtils.formatNaira(completedSales), Modifier.weight(1.4f))
              }
            }
          }
        }

        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Products", "Orders").forEach { tab ->
              FilterChip(
                selected = selectedTab == tab,
                onClick = { selectedTab = tab },
                label = { Text("$tab (${if (tab == "Products") shopProducts.size else shopOrders.size})") },
              )
            }
          }
        }

        if (selectedTab == "Products") {
          items(shopProducts, key = { it.id }) { prod ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                ProductVisual(
                  visualKey = prod.visualKey,
                  contentDescription = prod.name,
                  modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(10.dp)),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(prod.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(FormatUtils.formatNaira(prod.priceNgn), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    ConditionBadge(prod.condition)
                  }
                  Text("Stock: ${prod.stockCount} ${if (prod.isHiddenByAdmin) "• Hidden by admin" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = {
                  editingProduct = prod
                  showAddProduct = true
                }) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit product")
                }
                IconButton(onClick = { onDeleteProduct(prod.id) }) {
                  Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete product", tint = DangerRed)
                }
              }
            }
          }
        } else {
          if (shopOrders.isEmpty()) {
            item {
              Text("No orders received by this shop yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(16.dp))
            }
          } else {
            items(shopOrders, key = { it.id }) { order ->
              MerchantOrderCard(order = order, onUpdateStatus = onUpdateOrderStatus)
            }
          }
        }
      }
    }
  }

  if (showAddProduct && activeShop != null) {
    ProductEditorDialog(
      existing = editingProduct,
      categories = state.categories,
      defaultCategoryId = state.categories.firstOrNull()?.id ?: "cat_other",
      onDismiss = { showAddProduct = false },
      onSave = { catId, name, compareKey, specs, desc, cond, price, stock, visualKey, special ->
        onSaveProduct(editingProduct?.id, activeShop.id, catId, name, compareKey, specs, desc, cond, price, stock, visualKey, special)
        showAddProduct = false
      },
    )
  }

  if (showRegisterShop) {
    RegisterShopDialog(
      onDismiss = { showRegisterShop = false },
      onSubmit = { name, owner, area, landmark, phone, desc, hours, pickup, delivery ->
        onRegisterShop(name, owner, area, landmark, phone, desc, hours, pickup, delivery)
        showRegisterShop = false
      },
    )
  }

  if (showEditShop && activeShop != null) {
    EditShopDialog(
      shop = activeShop,
      onDismiss = { showEditShop = false },
      onSave = { updated ->
        onSaveShop(updated)
        showEditShop = false
      },
    )
  }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
    }
  }
}

@Composable
private fun MerchantOrderCard(
  order: OrderEntity,
  onUpdateStatus: (OrderEntity, OrderStatus, String) -> Unit,
) {
  val status = runCatching { OrderStatus.valueOf(order.status) }.getOrDefault(OrderStatus.PENDING)
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(order.id, style = MaterialTheme.typography.titleSmall)
        Text(status.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      Text("${order.quantity}x ${order.productNameSnapshot}", style = MaterialTheme.typography.titleMedium)
      Text(
        text = "${FormatUtils.formatNaira(order.totalNgn)} • Buyer: ${order.customerName} (${order.customerPhone})",
        style = MaterialTheme.typography.bodySmall,
      )
      Text(
        text = "Area: ${order.customerNeighbourhood} — ${order.customerLandmark}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
        when (status) {
          OrderStatus.PENDING -> {
            Button(onClick = { onUpdateStatus(order, OrderStatus.ACCEPTED, "Seller accepted order") }, modifier = Modifier.weight(1f)) {
              Text("Accept")
            }
            OutlinedButton(onClick = { onUpdateStatus(order, OrderStatus.REJECTED, "Seller could not fulfill stock") }, modifier = Modifier.weight(1f)) {
              Text("Reject", color = DangerRed)
            }
          }

          OrderStatus.ACCEPTED -> {
            Button(onClick = { onUpdateStatus(order, OrderStatus.READY_FOR_PICKUP, "Ready for pickup/dispatch") }, modifier = Modifier.weight(1f)) {
              Text("Mark Ready")
            }
          }

          OrderStatus.READY_FOR_PICKUP -> {
            Button(onClick = { onUpdateStatus(order, OrderStatus.COMPLETED, "Item handed over & settled") }, modifier = Modifier.weight(1f)) {
              Text("Complete")
            }
          }

          else -> Unit
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
  existing: ProductEntity?,
  categories: List<CategoryEntity>,
  defaultCategoryId: String,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, ProductCondition, Long, Int, String, Boolean) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var compareKey by remember { mutableStateOf(existing?.compareGroupKey ?: "") }
  var specs by remember { mutableStateOf(existing?.specs ?: "") }
  var description by remember { mutableStateOf(existing?.description ?: "") }
  var priceStr by remember { mutableStateOf(existing?.priceNgn?.toString() ?: "") }
  var stockStr by remember { mutableStateOf(existing?.stockCount?.toString() ?: "5") }
  var catId by remember { mutableStateOf(existing?.categoryId ?: defaultCategoryId) }
  var condition by remember {
    mutableStateOf(
      existing?.let { runCatching { ProductCondition.valueOf(it.condition) }.getOrNull() } ?: ProductCondition.NEW,
    )
  }
  var visualKey by remember { mutableStateOf(existing?.visualKey ?: defaultCategoryId) }
  var isSpecial by remember { mutableStateOf(existing?.isSpecialOffer ?: false) }

  // Zero-permission Android Photo Picker
  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      visualKey = "uri:$uri"
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "Add Product Listing" else "Edit Product") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .clickable {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            .padding(10.dp),
        ) {
          ProductVisual(
            visualKey = visualKey,
            contentDescription = "Selected product image",
            modifier = Modifier
              .size(56.dp)
              .clip(RoundedCornerShape(10.dp)),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text("Product Image", style = MaterialTheme.typography.titleSmall)
            Text("Tap to pick from device gallery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, singleLine = true)
        OutlinedTextField(
          value = compareKey,
          onValueChange = { compareKey = it },
          label = { Text("Comparison Key (e.g. iphone_13_128)") },
          singleLine = true,
        )
        OutlinedTextField(
          value = priceStr,
          onValueChange = { priceStr = it.filter(Char::isDigit) },
          label = { Text("Price (₦ Naira)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        OutlinedTextField(
          value = stockStr,
          onValueChange = { stockStr = it.filter(Char::isDigit) },
          label = { Text("Stock Quantity") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
        )
        OutlinedTextField(value = specs, onValueChange = { specs = it }, label = { Text("Key Specs (storage, wattage, size)") })
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 2)
        Text("Condition", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          ProductCondition.entries.forEach { cond ->
            FilterChip(
              selected = condition == cond,
              onClick = { condition = cond },
              label = { Text(cond.label) },
            )
          }
        }
        Text("Category", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          categories.forEach { cat ->
            FilterChip(
              selected = catId == cat.id,
              onClick = {
                catId = cat.id
                if (!visualKey.startsWith("uri:")) visualKey = cat.id
              },
              label = { Text(cat.shortName) },
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Mark as Special Offer", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = isSpecial, onCheckedChange = { isSpecial = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            catId,
            name,
            compareKey,
            specs,
            description,
            condition,
            priceStr.toLongOrNull() ?: 1000L,
            stockStr.toIntOrNull() ?: 0,
            visualKey,
            isSpecial,
          )
        },
        enabled = name.isNotBlank() && (priceStr.toLongOrNull() ?: 0L) > 0L,
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun RegisterShopDialog(
  onDismiss: () -> Unit,
  onSubmit: (String, String, String, String, String, String, String, Boolean, Boolean) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var owner by remember { mutableStateOf("") }
  var area by remember { mutableStateOf(SakiLocations.neighbourhoods.first()) }
  var landmark by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var desc by remember { mutableStateOf("") }
  var hours by remember { mutableStateOf("Mon–Sat, 8:30 AM – 6:30 PM") }
  var pickup by remember { mutableStateOf(true) }
  var delivery by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Register Local Shop (Demo)") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Shop Name") }, singleLine = true)
        OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Owner Name") }, singleLine = true)
        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Saki Neighbourhood") }, singleLine = true)
        OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Recognisable Landmark") }, singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp") }, singleLine = true)
        OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Opening Hours") }, singleLine = true)
        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short Description") }, maxLines = 2)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Pickup Available")
          Switch(checked = pickup, onCheckedChange = { pickup = it })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Local Delivery Available")
          Switch(checked = delivery, onCheckedChange = { delivery = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(name, owner, area, landmark, phone, desc, hours, pickup, delivery) },
        enabled = name.isNotBlank() && phone.isNotBlank(),
      ) { Text("Create Shop") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Composable
private fun EditShopDialog(
  shop: ShopEntity,
  onDismiss: () -> Unit,
  onSave: (ShopEntity) -> Unit,
) {
  var name by remember { mutableStateOf(shop.name) }
  var area by remember { mutableStateOf(shop.neighbourhood) }
  var landmark by remember { mutableStateOf(shop.landmark) }
  var phone by remember { mutableStateOf(shop.phone) }
  var hours by remember { mutableStateOf(shop.openingHours) }
  var desc by remember { mutableStateOf(shop.description) }
  var pickup by remember { mutableStateOf(shop.pickupAvailable) }
  var delivery by remember { mutableStateOf(shop.deliveryAvailable) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Edit Shop Profile") },
    text = {
      Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Shop Name") }, singleLine = true)
        OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Saki Area") }, singleLine = true)
        OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark") }, singleLine = true)
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp") }, singleLine = true)
        OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Opening Hours") }, singleLine = true)
        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, maxLines = 2)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Pickup Available")
          Switch(checked = pickup, onCheckedChange = { pickup = it })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("Local Delivery Available")
          Switch(checked = delivery, onCheckedChange = { delivery = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            shop.copy(
              name = name.trim(),
              neighbourhood = area.trim(),
              landmark = landmark.trim(),
              phone = phone.trim(),
              whatsapp = phone.trim(),
              openingHours = hours.trim(),
              description = desc.trim(),
              pickupAvailable = pickup,
              deliveryAvailable = delivery,
            ),
          )
        },
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
