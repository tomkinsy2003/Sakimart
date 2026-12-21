package com.example.ui.screens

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FormatUtils
import com.example.data.model.ProductCondition
import com.example.data.model.SakiLocations
import com.example.data.model.SearchFilters
import com.example.data.model.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SakiProductCard
import com.example.ui.components.categoryIconFor
import com.example.ui.viewmodel.EnrichedProduct
import com.example.ui.viewmodel.MarketplaceUiState

@Composable
fun CategoriesScreen(
  state: MarketplaceUiState,
  onSelectCategory: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
      Text("Categories", style = MaterialTheme.typography.headlineMedium)
      Text(
        text = "12 curated departments for everyday shopping in Saki",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 156.dp),
      contentPadding = PaddingValues(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      items(state.activeCategories, key = { it.id }) { cat ->
        val count = state.enrichedProducts.count { it.product.categoryId == cat.id }
        val accent = Color(cat.tintHex)
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelectCategory(cat.id) }
            .testTag("category_card_${cat.id}"),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = categoryIconFor(cat.iconKey),
                contentDescription = cat.name,
                tint = accent,
                modifier = Modifier.size(24.dp),
              )
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = cat.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = cat.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Surface(
              color = accent.copy(alpha = 0.10f),
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "$count demo listing${if (count == 1) "" else "s"}",
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
  state: MarketplaceUiState,
  onQueryChange: (String) -> Unit,
  onFiltersChange: (SearchFilters) -> Unit,
  onResetFilters: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onCompareProduct: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onAddToCart: (EnrichedProduct) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showFilterSheet by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("Search & Compare", style = MaterialTheme.typography.headlineMedium)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        OutlinedTextField(
          value = state.filters.query,
          onValueChange = onQueryChange,
          placeholder = { Text("Product, spec, or Saki shop…") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (state.filters.query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("search_input_field"),
        )
        Surface(
          color = if (state.filters.activeCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { showFilterSheet = true }
            .testTag("open_filters_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = "Open filters",
              tint = if (state.filters.activeCount > 0) Color.White else MaterialTheme.colorScheme.onSurface,
            )
            if (state.filters.activeCount > 0) {
              Badge(
                containerColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(6.dp),
              ) { Text("${state.filters.activeCount}") }
            }
          }
        }
      }

      // Sort Chips Row
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SortOption.entries) { option ->
          FilterChip(
            selected = state.filters.sortOption == option,
            onClick = { onFiltersChange(state.filters.copy(sortOption = option)) },
            label = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "${state.filteredProducts.size} result${if (state.filteredProducts.size == 1) "" else "s"} in ${state.filters.neighbourhood ?: state.selectedLocation}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (state.filters.activeCount > 0) {
          TextButton(onClick = onResetFilters) {
            Text("Clear filters")
          }
        }
      }
    }

    if (state.filteredProducts.isEmpty()) {
      EmptyStateView(
        icon = Icons.Outlined.SearchOff,
        title = "No matching listings",
        subtitle = "Try broadening your search terms, removing condition/area filters, or searching another Saki neighbourhood.",
        actionLabel = "Reset Filters",
        onAction = {
          onQueryChange("")
          onResetFilters()
        },
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(state.filteredProducts.chunked(2)) { pair ->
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
      }
    }
  }

  if (showFilterSheet) {
    ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
      FilterSheetContent(
        state = state,
        onApply = { updated ->
          onFiltersChange(updated)
          showFilterSheet = false
        },
        onReset = {
          onResetFilters()
          showFilterSheet = false
        },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterSheetContent(
  state: MarketplaceUiState,
  onApply: (SearchFilters) -> Unit,
  onReset: () -> Unit,
) {
  var draft by remember { mutableStateOf(state.filters) }
  val maxPriceOptions = listOf<Long?>(null, 30_000, 100_000, 350_000, 600_000)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("Filter Listings", style = MaterialTheme.typography.headlineSmall)

    Text("Category", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = draft.categoryId == null,
        onClick = { draft = draft.copy(categoryId = null) },
        label = { Text("All") },
      )
      state.activeCategories.forEach { cat ->
        FilterChip(
          selected = draft.categoryId == cat.id,
          onClick = { draft = draft.copy(categoryId = cat.id) },
          label = { Text(cat.shortName) },
        )
      }
    }

    HorizontalDivider()
    Text("Condition", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = draft.condition == null,
        onClick = { draft = draft.copy(condition = null) },
        label = { Text("Any") },
      )
      ProductCondition.entries.forEach { cond ->
        FilterChip(
          selected = draft.condition == cond,
          onClick = { draft = draft.copy(condition = cond) },
          label = { Text(cond.label) },
        )
      }
    }

    HorizontalDivider()
    Text("Maximum Price (₦)", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      maxPriceOptions.forEach { cap ->
        FilterChip(
          selected = draft.maxPriceNgn == cap,
          onClick = { draft = draft.copy(maxPriceNgn = cap) },
          label = { Text(if (cap == null) "Any" else "≤ ${FormatUtils.formatNaira(cap)}") },
        )
      }
    }

    HorizontalDivider()
    Text("Saki Neighbourhood", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = draft.neighbourhood == null,
        onClick = { draft = draft.copy(neighbourhood = null) },
        label = { Text("All Saki") },
      )
      SakiLocations.neighbourhoods.take(8).forEach { area ->
        FilterChip(
          selected = draft.neighbourhood == area,
          onClick = { draft = draft.copy(neighbourhood = area) },
          label = { Text(area) },
        )
      }
    }

    HorizontalDivider()
    Text("Merchant Shop", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      FilterChip(
        selected = draft.shopId == null,
        onClick = { draft = draft.copy(shopId = null) },
        label = { Text("All Shops") },
      )
      state.visibleShops.forEach { shop ->
        FilterChip(
          selected = draft.shopId == shop.id,
          onClick = { draft = draft.copy(shopId = shop.id) },
          label = { Text(shop.name.removeSuffix(" (Demo)")) },
        )
      }
    }

    HorizontalDivider()
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text("In Stock Only", style = MaterialTheme.typography.titleSmall)
        Text("Hide sold-out items", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Switch(
        checked = draft.inStockOnly,
        onCheckedChange = { draft = draft.copy(inStockOnly = it) },
      )
    }

    Text("Minimum Rating (Where Available)", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf(0f to "Any", 4f to "4.0+", 4.5f to "4.5+").forEach { (value, label) ->
        FilterChip(
          selected = draft.minRating == value,
          onClick = { draft = draft.copy(minRating = value) },
          label = { Text(label) },
        )
      }
    }

    Spacer(Modifier.height(6.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      TextButton(onClick = onReset, modifier = Modifier.weight(1f)) {
        Text("Reset")
      }
      Button(
        onClick = { onApply(draft) },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .weight(2f)
          .testTag("apply_filters_button"),
      ) {
        Text("Apply Filters")
      }
    }
  }
}

@Composable
fun FavouritesScreen(
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onCompareProduct: (String) -> Unit,
  onToggleFavourite: (String) -> Unit,
  onAddToCart: (EnrichedProduct) -> Unit,
  onBrowseHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val favItems = remember(state.enrichedProducts) {
    state.enrichedProducts.filter { it.isFavourite }
  }
  Column(modifier = modifier.fillMaxSize()) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = 4.dp, vertical = 10.dp),
    ) {
      IconButton(onClick = onBack) {
        Icon(
          imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
        )
      }
      Column {
        Text("Saved Favourites", style = MaterialTheme.typography.headlineSmall)
        Text(
          text = "${favItems.size} item${if (favItems.size == 1) "" else "s"} saved locally on this device",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (favItems.isEmpty()) {
      EmptyStateView(
        icon = Icons.Outlined.FavoriteBorder,
        title = "No saved items yet",
        subtitle = "Tap the heart icon on any listing in Saki to keep track of prices and compare shops later.",
        actionLabel = "Explore Marketplace",
        onAction = onBrowseHome,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(favItems.chunked(2)) { pair ->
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
      }
    }
  }
}
