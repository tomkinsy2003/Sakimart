package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryEntity
import com.example.data.local.PlatformSettingEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ReportEntity
import com.example.data.local.ShopEntity
import com.example.data.model.FormatUtils
import com.example.data.model.ReportStatus
import com.example.ui.components.VerificationChip
import com.example.ui.theme.DangerRed
import com.example.ui.viewmodel.MarketplaceUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
  state: MarketplaceUiState,
  onBack: () -> Unit,
  onApproveShop: (ShopEntity) -> Unit,
  onSuspendShop: (ShopEntity) -> Unit,
  onToggleProductHidden: (ProductEntity) -> Unit,
  onUpdateReportStatus: (ReportEntity, ReportStatus) -> Unit,
  onToggleCategory: (CategoryEntity) -> Unit,
  onSaveSettings: (PlatformSettingEntity) -> Unit,
) {
  var selectedTab by remember { mutableStateOf("Shops") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Admin Console (Demo)", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Overview metrics
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          AdminMetricCard("Shops", "${state.allShops.size}", "${state.pendingShopsCount} pending", Modifier.weight(1f))
          AdminMetricCard("Listings", "${state.allProducts.size}", "${state.allProducts.count { it.isHiddenByAdmin }} hidden", Modifier.weight(1f))
          AdminMetricCard("Reports", "${state.reports.size}", "${state.openReportsCount} open", Modifier.weight(1f))
        }
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Shops", "Listings", "Reports", "Categories", "Orders", "Settings").forEach { tab ->
            item {
              FilterChip(
                selected = selectedTab == tab,
                onClick = { selectedTab = tab },
                label = { Text(tab) },
              )
            }
          }
        }
      }

      when (selectedTab) {
        "Shops" -> {
          items(state.allShops, key = { it.id }) { shop ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(shop.name, style = MaterialTheme.typography.titleSmall)
                    Text("${shop.neighbourhood} • ${shop.ownerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  VerificationChip(shop.verificationStatus, shop.isDemoData)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  if (!shop.isApproved && !shop.isSuspended) {
                    Button(onClick = { onApproveShop(shop) }, modifier = Modifier.weight(1f)) {
                      Text("Approve")
                    }
                  }
                  OutlinedButton(onClick = { onSuspendShop(shop) }, modifier = Modifier.weight(1f)) {
                    Text(if (shop.isSuspended) "Reinstate" else "Suspend", color = if (shop.isSuspended) MaterialTheme.colorScheme.primary else DangerRed)
                  }
                }
              }
            }
          }
        }

        "Listings" -> {
          items(state.allProducts, key = { it.id }) { prod ->
            val shopName = state.allShops.find { it.id == prod.shopId }?.name ?: "Shop"
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(prod.name, style = MaterialTheme.typography.titleSmall)
                  Text("${FormatUtils.formatNaira(prod.priceNgn)} • ${shopName.removeSuffix(" (Demo)")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { onToggleProductHidden(prod) }) {
                  Text(if (prod.isHiddenByAdmin) "Restore" else "Hide")
                }
              }
            }
          }
        }

        "Reports" -> {
          if (state.reports.isEmpty()) {
            item {
              Text("No seller or listing reports submitted yet. Test submitting one from any product or shop screen.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(12.dp))
            }
          } else {
            items(state.reports, key = { it.id }) { report ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(report.targetName, style = MaterialTheme.typography.titleSmall)
                    Text(report.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                  }
                  Text("Reason: ${report.reason}", style = MaterialTheme.typography.bodySmall)
                  if (report.details.isNotBlank()) {
                    Text(report.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  if (report.status == ReportStatus.OPEN.name) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Button(onClick = { onUpdateReportStatus(report, ReportStatus.REVIEWED) }, modifier = Modifier.weight(1f)) {
                        Text("Mark Reviewed")
                      }
                      OutlinedButton(onClick = { onUpdateReportStatus(report, ReportStatus.DISMISSED) }, modifier = Modifier.weight(1f)) {
                        Text("Dismiss")
                      }
                    }
                  }
                }
              }
            }
          }
        }

        "Categories" -> {
          items(state.categories, key = { it.id }) { cat ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(cat.name, style = MaterialTheme.typography.titleSmall)
                  Text(cat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = cat.isEnabled, onCheckedChange = { onToggleCategory(cat) })
              }
            }
          }
        }

        "Orders" -> {
          items(state.orders, key = { it.id }) { order ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text(order.id, style = MaterialTheme.typography.titleSmall)
                  Text(order.status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Text("${order.quantity}x ${order.productNameSnapshot} • ${FormatUtils.formatNaira(order.totalNgn)}", style = MaterialTheme.typography.bodySmall)
                Text("${order.customerName} (${order.customerNeighbourhood})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }

        "Settings" -> {
          item {
            var notice by remember(state.settings) { mutableStateOf(state.settings.noticeBanner) }
            var allowReg by remember(state.settings) { mutableStateOf(state.settings.allowNewMerchantRegistration) }
            var reqApproval by remember(state.settings) { mutableStateOf(state.settings.requireAdminApprovalForShops) }

            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Platform Settings", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                  value = notice,
                  onValueChange = { notice = it },
                  label = { Text("Marketplace Safety Notice") },
                  maxLines = 3,
                  modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("Allow New Merchant Registration", style = MaterialTheme.typography.bodyMedium)
                  Switch(checked = allowReg, onCheckedChange = { allowReg = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text("Require Admin Approval for Shops", style = MaterialTheme.typography.bodyMedium)
                  Switch(checked = reqApproval, onCheckedChange = { reqApproval = it })
                }
                Spacer(Modifier.height(4.dp))
                Button(
                  onClick = {
                    onSaveSettings(
                      state.settings.copy(
                        noticeBanner = notice.trim(),
                        allowNewMerchantRegistration = allowReg,
                        requireAdminApprovalForShops = reqApproval,
                      ),
                    )
                  },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text("Save Settings")
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdminMetricCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
