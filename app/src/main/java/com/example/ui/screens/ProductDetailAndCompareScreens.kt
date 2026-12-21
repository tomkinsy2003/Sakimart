package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.FormatUtils
import com.example.data.model.ProductCondition
import com.example.data.model.ReportTargetType
import com.example.ui.components.ConditionBadge
import com.example.ui.components.ContactSellerRow
import com.example.ui.components.ProductVisual
import com.example.ui.components.ReportDialog
import com.example.ui.components.ShopAvatar
import com.example.ui.components.StarRatingRow
import com.example.ui.components.VerificationChip
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningGold
import com.example.ui.viewmodel.EnrichedProduct
import com.example.ui.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
  productId: String,
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onOpenShop: (String) -> Unit,
  onCompare: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onAddToCart: (EnrichedProduct) -> Unit,
  onSubmitReport: (ReportTargetType, String, String, String, String) -> Unit,
) {
  val context = LocalContext.current
  val enriched = state.enrichedProducts.find { it.product.id == productId }
  var showReport by remember { mutableStateOf(false) }

  if (enriched == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("Listing Unavailable") },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
          },
        )
      },
    ) { padding ->
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Text("This listing is no longer available.")
      }
    }
    return
  }

  val prod = enriched.product
  val shop = enriched.shop
  val compareList = state.compareGroupFor(prod)
  val productReviews = state.reviews.filter { it.productId == prod.id }
  val (shopAvg, shopCount) = state.shopRating(shop.id)

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Product Details", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { onToggleFavourite(prod.id) }) {
            Icon(
              imageVector = if (enriched.isFavourite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Save to favourites",
              tint = if (enriched.isFavourite) DangerRed else MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(onClick = { showReport = true }) {
            Icon(Icons.Outlined.Flag, contentDescription = "Report listing")
          }
        },
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column {
            Text("Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = FormatUtils.formatNaira(prod.priceNgn),
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Button(
            onClick = { onAddToCart(enriched) },
            enabled = prod.stockCount > 0,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("detail_add_to_cart_button"),
          ) {
            Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (prod.stockCount > 0) "Add to Cart" else "Out of Stock")
          }
        }
      }
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        ) {
          ProductVisual(
            visualKey = prod.visualKey,
            contentDescription = prod.name,
            modifier = Modifier.fillMaxSize(),
          )
          Surface(
            color = Color.Black.copy(alpha = 0.62f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(12.dp),
          ) {
            Text(
              text = if (prod.isDemoData) "Demo Listing" else "Live Listing",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Main Info
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ConditionBadge(conditionName = prod.condition)
            enriched.category?.let {
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(6.dp),
              ) {
                Text(
                  text = it.shortName,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = if (prod.stockCount > 0) "${prod.stockCount} available" else "Out of stock",
              style = MaterialTheme.typography.labelSmall,
              color = if (prod.stockCount > 0) SuccessGreen else DangerRed,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Text(prod.name, style = MaterialTheme.typography.headlineMedium)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = FormatUtils.formatNaira(prod.priceNgn),
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.primary,
            )
            if (prod.originalPriceNgn != null && prod.originalPriceNgn > prod.priceNgn) {
              Text(
                text = FormatUtils.formatNaira(prod.originalPriceNgn),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = TextDecoration.LineThrough,
              )
            }
          }
          StarRatingRow(rating = enriched.avgRating, count = enriched.reviewCount, isDemoHint = true)
        }
      }

      // Compare Prices Callout
      if (compareList.size > 1) {
        item {
          Surface(
            color = EmeraldContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable { onCompare(prod.id) }
              .testTag("detail_compare_prices_button"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(26.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Compare ${compareList.size} Saki Offers",
                  style = MaterialTheme.typography.titleSmall,
                  color = OnEmeraldContainer,
                )
                Text(
                  text = "Prices from ${FormatUtils.formatNaira(enriched.lowestComparePrice)} — review condition & specs side by side.",
                  style = MaterialTheme.typography.bodySmall,
                  color = OnEmeraldContainer.copy(alpha = 0.88f),
                )
              }
              Text("Compare", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
            }
          }
        }
      }

      // Specifications & Description
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("Specifications & Details", style = MaterialTheme.typography.titleMedium)
            Text(prod.specs, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            HorizontalDivider()
            Text(prod.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      // Seller Card & Direct Contact
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenShop(shop.id) },
            ) {
              ShopAvatar(name = shop.name, colorHex = shop.avatarColorHex, size = 48.dp)
              Column(modifier = Modifier.weight(1f)) {
                Text(shop.name, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                  Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                  Text("${shop.neighbourhood}, Saki", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(shop.landmark, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              VerificationChip(statusName = shop.verificationStatus, isDemoData = shop.isDemoData)
              StarRatingRow(rating = shopAvg, count = shopCount, isDemoHint = true)
            }
            Row(
              horizontalArrangement = Arrangement.spacedBy(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Outlined.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text(
                  text = if (shop.pickupAvailable) "Shop Pickup" else "No Pickup",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Outlined.LocalShipping, contentDescription = null, tint = if (shop.deliveryAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Text(
                  text = if (shop.deliveryAvailable) "Local Delivery (confirm fee)" else "Arrange own delivery",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
            }
            ContactSellerRow(
              phone = shop.phone,
              whatsapp = shop.whatsapp,
              whatsappMessage = "Hello ${shop.name}, I saw ${prod.name} (${FormatUtils.formatNaira(prod.priceNgn)}) on SakiMart. Is it still available?",
              context = context,
            )
            OutlinedButton(
              onClick = { onOpenShop(shop.id) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text("View Full Shop Profile")
            }
          }
        }
      }

      // Reviews Section
      item {
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("Customer Reviews (${productReviews.size})", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "Only verified completed orders can post new reviews.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (productReviews.isEmpty()) {
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "No reviews yet for this listing.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
              )
            }
          } else {
            productReviews.forEach { rev ->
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
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(rev.reviewerName, style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      repeat(rev.rating) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = WarningGold, modifier = Modifier.size(14.dp))
                      }
                    }
                  }
                  Text(
                    text = if (rev.isDemoSeed) "Sample demo review • ${FormatUtils.formatShortDate(rev.createdAt)}" else "Verified completed order • ${FormatUtils.formatShortDate(rev.createdAt)}",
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
    }
  }

  if (showReport) {
    ReportDialog(
      targetLabel = prod.name,
      onDismiss = { showReport = false },
      onSubmit = { reason, details ->
        onSubmitReport(ReportTargetType.PRODUCT, prod.id, prod.name, reason, details)
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparePricesScreen(
  productId: String,
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onOpenShop: (String) -> Unit,
  onAddToCart: (EnrichedProduct) -> Unit,
) {
  val context = LocalContext.current
  val seed = state.enrichedProducts.find { it.product.id == productId }
  val offers = remember(seed, state.enrichedProducts) {
    if (seed == null) emptyList() else state.compareGroupFor(seed.product)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Compare Prices", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { padding ->
    if (offers.isEmpty()) {
      Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Text("No comparison listings found.")
      }
      return@Scaffold
    }
    val lowest = offers.minOf { it.product.priceNgn }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Compare carefully before choosing",
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = "Similar products may differ in condition (New vs Fairly Used), storage, wattage, or included accessories. Always confirm specs with the Saki seller.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      items(offers, key = { it.product.id }) { ep ->
        val isLowest = ep.product.priceNgn == lowest
        val cond = runCatching { ProductCondition.valueOf(ep.product.condition) }.getOrDefault(ProductCondition.NEW)
        val (shopAvg, shopCount) = state.shopRating(ep.shop.id)

        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(18.dp),
          border = BorderStroke(
            width = if (isLowest) 2.dp else 1.dp,
            color = if (isLowest) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("compare_card_${ep.product.id}"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (isLowest) {
                Surface(color = EmeraldPrimary, shape = RoundedCornerShape(8.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                    Text("Lowest Price", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                  }
                }
              } else {
                val diff = ep.product.priceNgn - lowest
                Text(
                  text = "+${FormatUtils.formatNaira(diff)} vs lowest",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              ConditionBadge(conditionName = ep.product.condition)
            }

            Row(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              ProductVisual(
                visualKey = ep.product.visualKey,
                contentDescription = ep.product.name,
                modifier = Modifier
                  .size(74.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onOpenProduct(ep.product.id) },
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(ep.product.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = FormatUtils.formatNaira(ep.product.priceNgn),
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "${cond.label} • ${ep.product.stockCount} in stock",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Specs: ${ep.product.specs}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(10.dp),
              )
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onOpenShop(ep.shop.id) }
                .padding(vertical = 2.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(ep.shop.name, style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "${ep.shop.neighbourhood} • ${if (ep.shop.deliveryAvailable) "Pickup / Delivery" else "Pickup only"}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              StarRatingRow(rating = shopAvg, count = shopCount, isDemoHint = true)
            }

            ContactSellerRow(
              phone = ep.shop.phone,
              whatsapp = ep.shop.whatsapp,
              whatsappMessage = "Hi ${ep.shop.name}, comparing prices on SakiMart for ${ep.product.name} (${FormatUtils.formatNaira(ep.product.priceNgn)}). Can I confirm specs?",
              context = context,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { onOpenProduct(ep.product.id) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Text("Details")
              }
              Button(
                onClick = { onAddToCart(ep) },
                enabled = ep.product.stockCount > 0,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Text("Add to Cart")
              }
            }
          }
        }
      }
    }
  }
}
