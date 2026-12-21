package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.OrderEntity
import com.example.data.local.parseHistory
import com.example.data.model.DeliveryOption
import com.example.data.model.FormatUtils
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.SakiLocations
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductVisual
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.WarningGold
import com.example.ui.viewmodel.MarketplaceUiState

@Composable
fun CartScreen(
  state: MarketplaceUiState,
  onSetQty: (String, Int) -> Unit,
  onRemove: (String) -> Unit,
  onProceedToCheckout: () -> Unit,
  onExplore: () -> Unit,
  onOpenProduct: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
      Text("Shopping Cart", style = MaterialTheme.typography.headlineMedium)
      Text(
        text = "${state.cartItemCount} item${if (state.cartItemCount == 1) "" else "s"} • No online card payment required",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (state.cartLines.isEmpty()) {
      EmptyStateView(
        icon = Icons.Outlined.ShoppingCart,
        title = "Your cart is empty",
        subtitle = "Compare prices across Saki shops and add items to prepare a pickup or local delivery order.",
        actionLabel = "Browse Products",
        onAction = onExplore,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        items(state.cartLines, key = { it.product.id }) { line ->
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ProductVisual(
                visualKey = line.product.visualKey,
                contentDescription = line.product.name,
                modifier = Modifier
                  .size(72.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onOpenProduct(line.product.id) },
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(line.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                Text(
                  text = "${line.shop.name.removeSuffix(" (Demo)")} • ${line.shop.neighbourhood}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = FormatUtils.formatNaira(line.lineTotal),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onSetQty(line.product.id, line.item.quantity - 1) }) {
                      Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(18.dp))
                    }
                    Text(
                      text = "${line.item.quantity}",
                      style = MaterialTheme.typography.titleSmall,
                      modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    IconButton(
                      onClick = { onSetQty(line.product.id, line.item.quantity + 1) },
                      enabled = line.item.quantity < line.product.stockCount,
                    ) {
                      Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", modifier = Modifier.size(18.dp))
                    }
                  }
                  IconButton(onClick = { onRemove(line.product.id) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove item", tint = DangerRed)
                  }
                }
              }
            }
          }
        }

        item {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Delivery fees are NOT auto-estimated. Confirm local rider charges directly with each shop after submitting.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Items Subtotal", style = MaterialTheme.typography.titleMedium)
            Text(
              text = FormatUtils.formatNaira(state.cartSubtotal),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Button(
            onClick = onProceedToCheckout,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("proceed_checkout_button"),
          ) {
            Text("Continue to Checkout")
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onSubmitOrder: (
    name: String,
    phone: String,
    neighbourhood: String,
    landmark: String,
    delivery: DeliveryOption,
    payment: PaymentMethod,
    note: String,
  ) -> Unit,
) {
  var name by remember { mutableStateOf(state.profile.fullName) }
  var phone by remember { mutableStateOf(state.profile.phone) }
  var neighbourhood by remember { mutableStateOf(state.profile.neighbourhood.ifBlank { SakiLocations.neighbourhoods.first() }) }
  var landmark by remember { mutableStateOf(state.profile.landmark) }
  var deliveryOption by remember { mutableStateOf(DeliveryOption.SHOP_PICKUP) }
  var paymentMethod by remember { mutableStateOf(PaymentMethod.PAY_ON_PICKUP) }
  var note by remember { mutableStateOf("") }
  var showAreaPicker by remember { mutableStateOf(false) }

  val allSupportDelivery = remember(state.cartLines) {
    state.cartLines.isNotEmpty() && state.cartLines.all { it.shop.deliveryAvailable }
  }
  val formValid = name.isNotBlank() && phone.isNotBlank() && state.cartLines.isNotEmpty()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Checkout", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Delivery Method
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("1. Pickup or Local Delivery", style = MaterialTheme.typography.titleMedium)
          DeliveryOption.entries.forEach { option ->
            val enabled = option != DeliveryOption.LOCAL_DELIVERY || allSupportDelivery
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = enabled) {
                  deliveryOption = option
                  if (option == DeliveryOption.SHOP_PICKUP && paymentMethod == PaymentMethod.PAY_ON_DELIVERY) {
                    paymentMethod = PaymentMethod.PAY_ON_PICKUP
                  }
                }
                .padding(vertical = 4.dp),
            ) {
              RadioButton(
                selected = deliveryOption == option,
                onClick = if (enabled) ({ deliveryOption = option }) else null,
                enabled = enabled,
              )
              Spacer(Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = option.label,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = if (option == DeliveryOption.LOCAL_DELIVERY && !allSupportDelivery)
                    "One or more shops in your cart offer pickup only — pick Shop Pickup or Arrange with Seller."
                  else option.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Customer Details
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("2. Your Contact & Saki Location", style = MaterialTheme.typography.titleMedium)
          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number (Calls / WhatsApp)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedButton(
            onClick = { showAreaPicker = true },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text("Neighbourhood: $neighbourhood")
          }
          OutlinedTextField(
            value = landmark,
            onValueChange = { landmark = it },
            label = { Text("Nearest Landmark (e.g., Baptist Junction)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note for seller (optional)") },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      // Payment Method (No Card Data!)
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("3. Payment Method", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "No card or banking credentials are collected in SakiMart.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
          PaymentMethod.entries.forEach { method ->
            val enabled = method != PaymentMethod.PAY_ON_DELIVERY || allSupportDelivery
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = enabled) { paymentMethod = method }
                .padding(vertical = 4.dp),
            ) {
              RadioButton(
                selected = paymentMethod == method,
                onClick = if (enabled) ({ paymentMethod = method }) else null,
                enabled = enabled,
              )
              Spacer(Modifier.width(6.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(method.label, style = MaterialTheme.typography.titleSmall)
                Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }

      // Summary & Submit
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Order Summary (${state.cartItemCount} items)", style = MaterialTheme.typography.titleMedium)
          state.cartLines.forEach { line ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("${line.item.quantity}x ${line.product.name}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
              Text(FormatUtils.formatNaira(line.lineTotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
          }
          HorizontalDivider()
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Subtotal (Excl. any delivery fee)", style = MaterialTheme.typography.titleSmall)
            Text(FormatUtils.formatNaira(state.cartSubtotal), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
          }
          Spacer(Modifier.height(6.dp))
          Button(
            onClick = {
              onSubmitOrder(name, phone, neighbourhood, landmark, deliveryOption, paymentMethod, note)
            },
            enabled = formValid,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("submit_order_button"),
          ) {
            Text("Submit Order")
          }
        }
      }
    }
  }

  if (showAreaPicker) {
    LocationPickerDialog(
      selectedLocation = neighbourhood,
      onSelect = {
        neighbourhood = it
        showAreaPicker = false
      },
      onDismiss = { showAreaPicker = false },
    )
  }
}

@Composable
fun OrdersScreen(
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onSubmitReview: (OrderEntity, Int, String) -> Unit,
  onOpenShop: (String) -> Unit,
  onExplore: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableStateOf("All") }
  var reviewTarget by remember { mutableStateOf<OrderEntity?>(null) }

  val filtered = remember(state.orders, selectedTab) {
    when (selectedTab) {
      "Active" -> state.orders.filter { it.status in listOf(OrderStatus.PENDING.name, OrderStatus.ACCEPTED.name, OrderStatus.READY_FOR_PICKUP.name) }
      "Completed" -> state.orders.filter { it.status == OrderStatus.COMPLETED.name }
      else -> state.orders
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text("My Orders", style = MaterialTheme.typography.headlineSmall)
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(start = 12.dp),
      ) {
        listOf("All", "Active", "Completed").forEach { tab ->
          FilterChip(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            label = { Text(tab) },
          )
        }
      }
    }

    if (filtered.isEmpty()) {
      EmptyStateView(
        icon = Icons.Outlined.ReceiptLong,
        title = "No orders here yet",
        subtitle = "Orders you submit will show status history and verified review options once completed.",
        actionLabel = "Start Shopping",
        onAction = onExplore,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(filtered, key = { it.id }) { order ->
          val shopName = state.allShops.find { it.id == order.shopId }?.name ?: "Local Shop"
          OrderCard(
            order = order,
            shopName = shopName,
            onOpenShop = { onOpenShop(order.shopId) },
            onReviewClick = { reviewTarget = order },
          )
        }
      }
    }
  }

  reviewTarget?.let { order ->
    WriteReviewDialog(
      productName = order.productNameSnapshot,
      onDismiss = { reviewTarget = null },
      onSubmit = { rating, comment ->
        onSubmitReview(order, rating, comment)
        reviewTarget = null
      },
    )
  }
}

@Composable
private fun OrderCard(
  order: OrderEntity,
  shopName: String,
  onOpenShop: () -> Unit,
  onReviewClick: () -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  val status = runCatching { OrderStatus.valueOf(order.status) }.getOrDefault(OrderStatus.PENDING)
  val history = remember(order.statusHistorySerialized) { parseHistory(order.statusHistorySerialized) }
  val (badgeBg, badgeFg) = when (status) {
    OrderStatus.COMPLETED -> EmeraldContainer to OnEmeraldContainer
    OrderStatus.REJECTED, OrderStatus.CANCELLED -> Color(0xFFFBEAE8) to DangerRed
    else -> AmberContainer to OnAmberContainer
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(order.id, style = MaterialTheme.typography.titleSmall)
        Surface(color = badgeBg, shape = RoundedCornerShape(8.dp)) {
          Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = badgeFg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
      Text(order.productNameSnapshot, style = MaterialTheme.typography.titleMedium)
      Text(
        text = "${order.quantity}x • ${FormatUtils.formatNaira(order.totalNgn)} • ${shopName.removeSuffix(" (Demo)")}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "${order.customerNeighbourhood} • Placed ${FormatUtils.formatDate(order.createdAt)}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(onClick = { expanded = !expanded }) {
          Text(if (expanded) "Hide History" else "Order History")
          Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(onClick = onOpenShop, shape = RoundedCornerShape(10.dp)) {
            Text("Shop", style = MaterialTheme.typography.labelMedium)
          }
          if (status == OrderStatus.COMPLETED && !order.hasReviewed) {
            Button(
              onClick = onReviewClick,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("write_review_${order.id}"),
            ) {
              Text("Review", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          history.forEach { entry ->
            Column {
              Text(
                text = "${entry.status.label} • ${FormatUtils.formatDate(entry.timestamp)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
              Text(entry.note, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WriteReviewDialog(
  productName: String,
  onDismiss: () -> Unit,
  onSubmit: (Int, String) -> Unit,
) {
  var rating by remember { mutableIntStateOf(5) }
  var comment by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Verified Purchase Review") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(productName, style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          (1..5).forEach { star ->
            IconButton(onClick = { rating = star }) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "$star stars",
                tint = if (star <= rating) WarningGold else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(28.dp),
              )
            }
          }
        }
        OutlinedTextField(
          value = comment,
          onValueChange = { comment = it },
          label = { Text("Share your experience with this Saki seller") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(rating, comment) },
        enabled = comment.isNotBlank(),
      ) {
        Text("Post Review")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
