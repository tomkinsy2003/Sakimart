package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.ShopEntity
import com.example.data.model.FormatUtils
import com.example.data.model.SakiLocations
import com.example.ui.components.DemoTransparencyBanner
import com.example.ui.components.SakiProductCard
import com.example.ui.components.ShopAvatar
import com.example.ui.components.StarRatingRow
import com.example.ui.components.VerificationChip
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.EnrichedProduct
import com.example.ui.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  state: MarketplaceUiState,
  onSelectLocation: (String) -> Unit,
  onDismissDemoBanner: () -> Unit,
  onOpenSearch: (String) -> Unit,
  onOpenCategory: (String) -> Unit,
  onOpenAllCategories: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onCompareProduct: (String) -> Unit,
  onOpenShop: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onAddToCart: (EnrichedProduct) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showLocationPicker by remember { mutableStateOf(false) }

  val areaFiltered = remember(state.enrichedProducts, state.selectedLocation) {
    if (state.selectedLocation == SakiLocations.ALL_TOWN) state.enrichedProducts
    else state.enrichedProducts.filter { it.shop.neighbourhood.equals(state.selectedLocation, ignoreCase = true) }
  }
  val popularProducts = remember(areaFiltered) {
    areaFiltered.sortedByDescending { it.product.popularityScore }.take(8)
  }
  val recentProducts = remember(areaFiltered) {
    areaFiltered.sortedByDescending { it.product.createdAt }.take(8)
  }
  val specialOffers = remember(areaFiltered) {
    areaFiltered.filter { it.product.isSpecialOffer }.take(8)
  }
  val compareSpotlights = remember(state.enrichedProducts) {
    state.enrichedProducts
      .groupBy { it.product.compareGroupKey }
      .values
      .filter { it.size > 1 }
      .sortedByDescending { it.size }
      .take(4)
  }
  val recommendedShops = remember(state.visibleShops, state.selectedLocation) {
    val shops = if (state.selectedLocation == SakiLocations.ALL_TOWN) state.visibleShops
    else state.visibleShops.filter { it.neighbourhood.equals(state.selectedLocation, ignoreCase = true) }
    shops.ifEmpty { state.visibleShops }.take(6)
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    // Top Header: Brand + Saki Location Selector
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "SakiMart",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Local Marketplace • Oyo State",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
              .clip(RoundedCornerShape(24.dp))
              .clickable { showLocationPicker = true }
              .testTag("location_picker_chip"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = "Selected area",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = if (state.selectedLocation == SakiLocations.ALL_TOWN) "Saki (All)" else state.selectedLocation,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Change Saki neighbourhood",
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        // Prominent Search Bar
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpenSearch("") }
            .testTag("home_search_bar"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text = "Search iPhone 13, blender, rice, shops in Saki…",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = "Filters",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    // Demo Data Transparency Banner
    if (!state.demoBannerDismissed) {
      item {
        DemoTransparencyBanner(
          onDismiss = onDismissDemoBanner,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }

    // Hero Promotional Banner
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .height(192.dp)
          .clip(RoundedCornerShape(20.dp))
          .clickable { onOpenSearch("iPhone 13") }
          .testTag("home_hero_banner"),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_saki),
          contentDescription = "Saki local shopping marketplace showcase",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(
                  EmeraldDark.copy(alpha = 0.90f),
                  EmeraldPrimary.copy(alpha = 0.62f),
                  Color.Transparent,
                ),
              ),
            ),
        )
        Column(
          verticalArrangement = Arrangement.Center,
          modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        ) {
          Surface(
            color = AmberAccent,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = "COMPARE LOCAL PRICES",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Spacer(Modifier.height(8.dp))
          Text(
            text = "Find It in Saki.\nCompare Before You Buy.",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            modifier = Modifier.fillMaxWidth(0.76f),
          )
          Spacer(Modifier.height(10.dp))
          Button(
            onClick = { onOpenSearch("iPhone 13") },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = EmeraldDark),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
          ) {
            Text("Compare iPhone 13", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // Categories Row
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Shop by Category",
          actionLabel = "View all",
          onAction = onOpenAllCategories,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(state.activeCategories, key = { it.id }) { category ->
            CompactCategoryChip(
              category = category,
              onClick = { onOpenCategory(category.id) },
            )
          }
        }
      }
    }

    // Price Comparison Spotlight
    if (compareSpotlights.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            title = "Compare Prices Across Saki",
            subtitle = "Same or similar items from multiple local shops",
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(compareSpotlights, key = { it.first().product.compareGroupKey }) { group ->
              val sorted = group.sortedBy { it.product.priceNgn }
              val cheapest = sorted.first()
              val priciest = sorted.last()
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier
                  .width(268.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onCompareProduct(cheapest.product.id) }
                  .testTag("compare_spotlight_${cheapest.product.compareGroupKey}"),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Surface(
                      color = MaterialTheme.colorScheme.primaryContainer,
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.CompareArrows,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = "${group.size} local offers",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.primary,
                          fontWeight = FontWeight.Bold,
                        )
                      }
                    }
                    Text(
                      text = "See all",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Text(
                    text = cheapest.product.name.substringBefore(" —"),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = "From ${FormatUtils.formatNaira(cheapest.product.priceNgn)}",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    if (priciest.product.priceNgn > cheapest.product.priceNgn) {
                      Text(
                        text = "to ${FormatUtils.formatNaira(priciest.product.priceNgn)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  Text(
                    text = "Check condition & specs before choosing",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Special Offers
    if (specialOffers.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            title = "Special Offers",
            actionLabel = "Search all",
            onAction = { onOpenSearch("") },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(specialOffers, key = { it.product.id }) { ep ->
              SakiProductCard(
                item = ep,
                onClick = { onOpenProduct(ep.product.id) },
                onToggleFavourite = { onToggleFavourite(ep.product.id) },
                onAddToCart = { onAddToCart(ep) },
                onCompareClick = { onCompareProduct(ep.product.id) },
                modifier = Modifier.width(178.dp),
              )
            }
          }
        }
      }
    }

    // Popular Products in Saki (2-column grid chunks)
    item {
      SectionHeader(
        title = if (state.selectedLocation == SakiLocations.ALL_TOWN) "Popular in Saki" else "Popular in ${state.selectedLocation}",
        actionLabel = "See all",
        onAction = { onOpenSearch("") },
        modifier = Modifier.padding(horizontal = 16.dp),
      )
    }

    if (popularProducts.isEmpty()) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text("No demo listings in ${state.selectedLocation} yet", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { onSelectLocation(SakiLocations.ALL_TOWN) }) {
              Text("Show all Saki neighbourhoods")
            }
          }
        }
      }
    } else {
      items(popularProducts.chunked(2)) { pair ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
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
    }

    // Recommended Shops
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          title = "Local Shops (Demo)",
          subtitle = "Tap any merchant to inspect address, hours & contact info",
          modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(recommendedShops, key = { it.id }) { shop ->
            val (rating, count) = state.shopRating(shop.id)
            ShopPreviewCard(
              shop = shop,
              rating = rating,
              reviewCount = count,
              productCount = state.enrichedProducts.count { it.shop.id == shop.id },
              onClick = { onOpenShop(shop.id) },
            )
          }
        }
      }
    }

    // Recently Added
    if (recentProducts.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            title = "Recently Added",
            actionLabel = "Browse",
            onAction = { onOpenSearch("") },
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(recentProducts, key = { "recent_${it.product.id}" }) { ep ->
              SakiProductCard(
                item = ep,
                onClick = { onOpenProduct(ep.product.id) },
                onToggleFavourite = { onToggleFavourite(ep.product.id) },
                onAddToCart = { onAddToCart(ep) },
                onCompareClick = { onCompareProduct(ep.product.id) },
                modifier = Modifier.width(178.dp),
              )
            }
          }
        }
      }
    }

    // Local Logistics Safety Note
    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.Storefront,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("Saki Pickup & Delivery Reminder", style = MaterialTheme.typography.titleSmall)
            Text(
              text = state.settings.noticeBanner,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  if (showLocationPicker) {
    LocationPickerDialog(
      selectedLocation = state.selectedLocation,
      onSelect = { area ->
        onSelectLocation(area)
        showLocationPicker = false
      },
      onDismiss = { showLocationPicker = false },
    )
  }
}

@Composable
private fun SectionHeader(
  title: String,
  subtitle: String? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    if (actionLabel != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun CompactCategoryChip(
  category: CategoryEntity,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(74.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp)
      .testTag("home_cat_${category.id}"),
  ) {
    Box(
      modifier = Modifier
        .size(56.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color(category.tintHex).copy(alpha = 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = categoryIconFor(category.iconKey),
        contentDescription = category.name,
        tint = Color(category.tintHex),
        modifier = Modifier.size(26.dp),
      )
    }
    Spacer(Modifier.height(6.dp))
    Text(
      text = category.shortName,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun ShopPreviewCard(
  shop: ShopEntity,
  rating: Float?,
  reviewCount: Int,
  productCount: Int,
  onClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .width(236.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("shop_card_${shop.id}"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ShopAvatar(name = shop.name, colorHex = shop.avatarColorHex, size = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = shop.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${shop.neighbourhood}, Saki",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        VerificationChip(statusName = shop.verificationStatus, isDemoData = shop.isDemoData)
        Text(
          text = "$productCount items",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      StarRatingRow(rating = rating, count = reviewCount, isDemoHint = true)
    }
  }
}

@Composable
fun LocationPickerDialog(
  selectedLocation: String,
  onSelect: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val allAreas = listOf(SakiLocations.ALL_TOWN) + SakiLocations.neighbourhoods
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Select Saki Area", style = MaterialTheme.typography.headlineSmall) },
    text = {
      LazyColumn(modifier = Modifier.height(340.dp)) {
        items(allAreas) { area ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onSelect(area) }
              .padding(horizontal = 4.dp, vertical = 4.dp),
          ) {
            RadioButton(selected = area == selectedLocation, onClick = { onSelect(area) })
            Spacer(Modifier.width(6.dp))
            Text(area, style = MaterialTheme.typography.bodyLarge)
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}
