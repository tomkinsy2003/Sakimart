package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.model.FormatUtils
import com.example.data.model.ReportTargetType
import com.example.ui.components.ContactSellerRow
import com.example.ui.components.ReportDialog
import com.example.ui.components.SakiProductCard
import com.example.ui.components.ShopAvatar
import com.example.ui.components.StarRatingRow
import com.example.ui.components.VerificationChip
import com.example.ui.theme.WarningGold
import com.example.ui.viewmodel.EnrichedProduct
import com.example.ui.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopProfileScreen(
  shopId: String,
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onCompareProduct: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onAddToCart: (EnrichedProduct) -> Unit,
  onSubmitReport: (ReportTargetType, String, String, String, String) -> Unit,
) {
  val context = LocalContext.current
  val shop = state.allShops.find { it.id == shopId }
  var showReport by remember { mutableStateOf(false) }

  if (shop == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("Shop Profile") },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
          },
        )
      },
    ) { padding ->
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Text("Shop not found.")
      }
    }
    return
  }

  val shopProducts = remember(state.enrichedProducts, shopId) {
    state.enrichedProducts.filter { it.shop.id == shopId }
  }
  val shopReviews = remember(state.reviews, shopId) {
    state.reviews.filter { it.shopId == shopId }
  }
  val (avgRating, reviewCount) = state.shopRating(shopId)

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Shop Profile", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { showReport = true }) {
            Icon(Icons.Outlined.Flag, contentDescription = "Report shop")
          }
        },
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              ShopAvatar(name = shop.name, colorHex = shop.avatarColorHex, size = 56.dp)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(shop.name, style = MaterialTheme.typography.headlineSmall)
                VerificationChip(statusName = shop.verificationStatus, isDemoData = shop.isDemoData)
              }
            }
            Text(shop.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider()
            InfoRow(Icons.Rounded.LocationOn, "${shop.neighbourhood}, Saki — ${shop.landmark}")
            InfoRow(Icons.Outlined.Schedule, "Hours: ${shop.openingHours}")
            InfoRow(
              Icons.Outlined.Storefront,
              if (shop.pickupAvailable) "Shop pickup available" else "Pickup not listed",
            )
            InfoRow(
              Icons.Outlined.LocalShipping,
              if (shop.deliveryAvailable) "Local delivery available • ${shop.deliveryNote}" else "Pickup only • ${shop.deliveryNote}",
            )
            StarRatingRow(rating = avgRating, count = reviewCount, isDemoHint = true)
            ContactSellerRow(
              phone = shop.phone,
              whatsapp = shop.whatsapp,
              whatsappMessage = "Hello ${shop.name}, I found your shop on SakiMart.",
              context = context,
            )
          }
        }
      }

      item {
        Text(
          text = "Available Products (${shopProducts.size})",
          style = MaterialTheme.typography.headlineSmall,
        )
      }

      items(shopProducts.chunked(2)) { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          pair.forEach { ep ->
            SakiProductCard(
              item = ep,
              onClick = { onOpenProduct(ep.product.id) },
              onToggleFavourite = { onToggleFavourite(ep.product.id) },
              onAddToCart = { onAddToCart(ep) },
              onCompareClick = { onCompareProduct(ep.product.id) },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
      }

      if (shopReviews.isNotEmpty()) {
        item {
          Text("Shop Reviews (${shopReviews.size})", style = MaterialTheme.typography.headlineSmall)
        }
        items(shopReviews, key = { it.id }) { rev ->
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(rev.reviewerName, style = MaterialTheme.typography.titleSmall)
                Row {
                  repeat(rev.rating) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = WarningGold, modifier = Modifier.size(14.dp))
                  }
                }
              }
              Text(
                text = if (rev.isDemoSeed) "Sample review • ${FormatUtils.formatShortDate(rev.createdAt)}" else "Verified completed order • ${FormatUtils.formatShortDate(rev.createdAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
  }

  if (showReport) {
    ReportDialog(
      targetLabel = shop.name,
      onDismiss = { showReport = false },
      onSubmit = { reason, details ->
        onSubmitReport(ReportTargetType.SHOP, shop.id, shop.name, reason, details)
      },
    )
  }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
    Text(text, style = MaterialTheme.typography.bodyMedium)
  }
}
