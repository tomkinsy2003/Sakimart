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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SakiLocations
import com.example.data.model.UserRole
import com.example.ui.theme.DangerRed
import com.example.ui.viewmodel.MarketplaceUiState

@Composable
fun ProfileScreen(
  state: MarketplaceUiState,
  onSaveProfile: (name: String, phone: String, neighbourhood: String, landmark: String) -> Unit,
  onSwitchRole: (UserRole) -> Unit,
  onOpenFavourites: () -> Unit,
  onOpenOrders: () -> Unit,
  onOpenMerchantDashboard: () -> Unit,
  onOpenAdminDashboard: () -> Unit,
  onResetDemoData: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showEditProfile by remember { mutableStateOf(false) }
  var showResetConfirm by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text("Account & Roles", style = MaterialTheme.typography.headlineMedium)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = state.profile.fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(state.profile.fullName, style = MaterialTheme.typography.titleMedium)
            Text(state.profile.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = "${state.profile.neighbourhood}, Saki • ${state.profile.landmark}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          OutlinedButton(onClick = { showEditProfile = true }, shape = RoundedCornerShape(10.dp)) {
            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Edit")
          }
        }
      }
    }

    // Role Switcher for testing Customer / Merchant / Admin flows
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
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("Demo Workspace Role", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "Preview all three sides of SakiMart locally on this device.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UserRole.entries.forEach { role ->
              FilterChip(
                selected = state.activeRole == role,
                onClick = {
                  onSwitchRole(role)
                  when (role) {
                    UserRole.MERCHANT -> onOpenMerchantDashboard()
                    UserRole.ADMIN -> onOpenAdminDashboard()
                    UserRole.CUSTOMER -> Unit
                  }
                },
                label = { Text(role.label) },
                modifier = Modifier.testTag("role_chip_${role.name.lowercase()}"),
              )
            }
          }
        }
      }
    }

    // Quick Shortcuts
    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
      ) {
        Column {
          ProfileMenuRow(
            icon = Icons.Outlined.FavoriteBorder,
            title = "Saved Favourites",
            subtitle = "${state.favourites.size} saved listings",
            onClick = onOpenFavourites,
          )
          HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
          ProfileMenuRow(
            icon = Icons.Outlined.ReceiptLong,
            title = "Orders & Status History",
            subtitle = "${state.orders.size} order(s) tracked locally",
            onClick = onOpenOrders,
          )
          HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
          ProfileMenuRow(
            icon = Icons.Outlined.Storefront,
            title = "Merchant Dashboard",
            subtitle = "Manage shop profile, listings, prices & orders",
            onClick = onOpenMerchantDashboard,
            testTag = "open_merchant_dashboard_row",
          )
          HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
          ProfileMenuRow(
            icon = Icons.Outlined.AdminPanelSettings,
            title = "Administrator Dashboard",
            subtitle = "${state.pendingShopsCount} pending shop(s) • ${state.openReportsCount} open report(s)",
            onClick = onOpenAdminDashboard,
            testTag = "open_admin_dashboard_row",
          )
        }
      }
    }

    // Local Architecture & Firebase Readiness Card
    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.CloudQueue,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Local Demo Storage (Firebase-Ready)", style = MaterialTheme.typography.titleSmall)
            Text(
              text = "This prototype persists data on-device using Room SQLite — it does not sync across multiple users yet. The MarketplaceRepository interface is cleanly separated so Firebase Auth, Firestore, and Cloud Storage can plug in later.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Reset Demo Data
    item {
      OutlinedButton(
        onClick = { showResetConfirm = true },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f)),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
      ) {
        Icon(Icons.Outlined.RestartAlt, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Reset Demo Data", color = DangerRed)
      }
    }
  }

  if (showEditProfile) {
    var name by remember { mutableStateOf(state.profile.fullName) }
    var phone by remember { mutableStateOf(state.profile.phone) }
    var area by remember { mutableStateOf(state.profile.neighbourhood) }
    var landmark by remember { mutableStateOf(state.profile.landmark) }

    AlertDialog(
      onDismissRequest = { showEditProfile = false },
      title = { Text("Edit Profile Details") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
          OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
          OutlinedTextField(
            value = area,
            onValueChange = { area = it },
            label = { Text("Saki Neighbourhood") },
            placeholder = { Text(SakiLocations.neighbourhoods.first()) },
            singleLine = true,
          )
          OutlinedTextField(value = landmark, onValueChange = { landmark = it }, label = { Text("Landmark") }, singleLine = true)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onSaveProfile(name, phone, area, landmark)
            showEditProfile = false
          },
        ) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } },
    )
  }

  if (showResetConfirm) {
    AlertDialog(
      onDismissRequest = { showResetConfirm = false },
      title = { Text("Reset Local Demo Data?") },
      text = { Text("This clears cart items, edits, custom listings, orders, and reports, restoring the default Saki demonstration catalog.") },
      confirmButton = {
        Button(
          onClick = {
            onResetDemoData()
            showResetConfirm = false
          },
        ) { Text("Reset") }
      },
      dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String? = null,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
    }
    Spacer(Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Icon(
      Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
