package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.FormatUtils
import com.example.data.model.ProductCondition
import com.example.data.model.VerificationStatus
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningGold
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.viewmodel.EnrichedProduct
import java.util.Locale

fun categoryIconFor(iconKey: String): ImageVector = when (iconKey) {
  "phone", "cat_phones" -> Icons.Outlined.Smartphone
  "laptop", "cat_computers" -> Icons.Outlined.Laptop
  "checkroom", "cat_fashion" -> Icons.Outlined.Checkroom
  "shopping_bag", "cat_shoes" -> Icons.Outlined.ShoppingBag
  "kitchen", "cat_home" -> Icons.Outlined.Kitchen
  "chair", "cat_furniture" -> Icons.Outlined.Chair
  "spa", "cat_beauty" -> Icons.Outlined.Spa
  "local_grocery_store", "cat_groceries" -> Icons.Outlined.LocalGroceryStore
  "construction", "cat_building" -> Icons.Outlined.Construction
  "directions_car", "cat_auto" -> Icons.Outlined.DirectionsCar
  "fitness_center", "cat_sports" -> Icons.Outlined.FitnessCenter
  else -> Icons.Outlined.Category
}

fun openPhoneDialer(context: Context, phone: String) {
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.filter { it.isDigit() || it == '+' }}"))
  runCatching { context.startActivity(intent) }
    .onFailure { Toast.makeText(context, "Phone dialer unavailable", Toast.LENGTH_SHORT).show() }
}

fun openWhatsAppChat(context: Context, phone: String, message: String) {
  val normalized = FormatUtils.sanitizePhoneForWhatsApp(phone)
  val encoded = Uri.encode(message)
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$normalized?text=$encoded"))
  runCatching { context.startActivity(intent) }
    .onFailure { Toast.makeText(context, "No app available to open WhatsApp link", Toast.LENGTH_SHORT).show() }
}

@Composable
fun ProductVisual(
  visualKey: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  when {
    visualKey.startsWith("uri:") -> {
      val uriString = visualKey.removePrefix("uri:")
      AsyncImage(
        model = uriString,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    visualKey in setOf("tech_phone", "tech_laptop", "tech_audio", "cat_phones", "cat_computers") -> {
      Image(
        painter = painterResource(id = R.drawable.img_showcase_tech),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    visualKey in setOf("fashion_shoes", "fashion_bag", "fashion_cloth", "fashion_watch", "cat_fashion", "cat_shoes") -> {
      Image(
        painter = painterResource(id = R.drawable.img_showcase_fashion),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    visualKey in setOf("home_blender", "home_kettle", "home_appliance", "cat_home") -> {
      Image(
        painter = painterResource(id = R.drawable.img_showcase_home),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
      )
    }

    else -> {
      val (bgStart, bgEnd, iconColor) = when (visualKey) {
        "cat_groceries" -> Triple(Color(0xFFE7F5EA), Color(0xFFD0EAD5), Color(0xFF2E7D32))
        "cat_building" -> Triple(Color(0xFFEEECE8), Color(0xFFDED9D0), Color(0xFF5D534A))
        "cat_furniture" -> Triple(Color(0xFFF3ECE6), Color(0xFFE5D7CB), Color(0xFF6B4F3B))
        "cat_beauty" -> Triple(Color(0xFFF7E9EF), Color(0xFFEED3DF), Color(0xFF8F3D5E))
        "cat_auto" -> Triple(Color(0xFFE8EEF1), Color(0xFFD4DEE4), Color(0xFF37474F))
        "cat_sports" -> Triple(Color(0xFFFBEFE6), Color(0xFFF6DCC9), Color(0xFFC85A17))
        else -> Triple(Color(0xFFE8F1EE), Color(0xFFD4E5DF), EmeraldPrimary)
      }
      Box(
        modifier = modifier.background(
          Brush.linearGradient(colors = listOf(bgStart, bgEnd)),
        ),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.72f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = categoryIconFor(visualKey),
            contentDescription = contentDescription,
            tint = iconColor,
            modifier = Modifier.size(28.dp),
          )
        }
      }
    }
  }
}

@Composable
fun ConditionBadge(conditionName: String, modifier: Modifier = Modifier) {
  val cond = runCatching { ProductCondition.valueOf(conditionName) }.getOrDefault(ProductCondition.NEW)
  val (bg, fg) = when (cond) {
    ProductCondition.NEW -> EmeraldContainer to OnEmeraldContainer
    ProductCondition.UK_USED -> AmberContainer to OnAmberContainer
    ProductCondition.REFURBISHED -> Color(0xFFE3EDF7) to Color(0xFF1A3A5C)
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(6.dp),
    modifier = modifier,
  ) {
    Text(
      text = cond.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}

@Composable
fun VerificationChip(statusName: String, isDemoData: Boolean, modifier: Modifier = Modifier) {
  val status = runCatching { VerificationStatus.valueOf(statusName) }.getOrDefault(VerificationStatus.PENDING)
  val (bg, fg, label) = when (status) {
    VerificationStatus.DEMO_VERIFIED -> Triple(EmeraldContainer, OnEmeraldContainer, if (isDemoData) "Demo Verified" else "Verified Shop")
    VerificationStatus.PENDING -> Triple(AmberContainer, OnAmberContainer, "Pending Review")
    VerificationStatus.SUSPENDED -> Triple(Color(0xFFFBEAE8), DangerRed, "Suspended")
  }
  Surface(
    color = bg,
    shape = RoundedCornerShape(20.dp),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      if (status == VerificationStatus.DEMO_VERIFIED) {
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = null,
          tint = EmeraldPrimary,
          modifier = Modifier.size(13.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

@Composable
fun ShopAvatar(
  name: String,
  colorHex: Long,
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  val initials = remember(name) {
    name.split(" ")
      .filter { it.isNotBlank() && !it.startsWith("(") }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "SM" }
  }
  Box(
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(12.dp))
      .background(Color(colorHex)),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.titleMedium,
      color = Color.White,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
fun StarRatingRow(
  rating: Float?,
  count: Int,
  isDemoHint: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    modifier = modifier,
  ) {
    if (rating != null && count > 0) {
      Icon(
        imageVector = Icons.Rounded.Star,
        contentDescription = null,
        tint = WarningGold,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = String.format(Locale.US, "%.1f", rating),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = if (isDemoHint) "($count sample)" else "($count)",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      Text(
        text = "No ratings yet",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun DemoTransparencyBanner(
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.2f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.Info,
        contentDescription = null,
        tint = OnAmberContainer,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Demo Prototype • Saki Sample Data",
          style = MaterialTheme.typography.labelMedium,
          color = OnAmberContainer,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Listings, prices & ratings are labelled demo data stored locally on-device.",
          style = MaterialTheme.typography.bodySmall,
          color = OnAmberContainer.copy(alpha = 0.9f),
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("dismiss_demo_banner_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Dismiss demo notice",
          tint = OnAmberContainer,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
fun SakiProductCard(
  item: EnrichedProduct,
  onClick: () -> Unit,
  onToggleFavourite: () -> Unit,
  onAddToCart: () -> Unit,
  onCompareClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val prod = item.product
  val discountPct = prod.originalPriceNgn?.takeIf { it > prod.priceNgn }?.let {
    (((it - prod.priceNgn) * 100) / it).toInt()
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    shadowElevation = 0.5.dp,
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("product_card_${prod.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(1.12f),
      ) {
        ProductVisual(
          visualKey = prod.visualKey,
          contentDescription = prod.name,
          modifier = Modifier.fillMaxSize(),
        )
        if (discountPct != null && discountPct > 0) {
          Surface(
            color = AmberAccent,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(8.dp),
          ) {
            Text(
              text = "-$discountPct%",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            )
          }
        }
        IconButton(
          onClick = onToggleFavourite,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .testTag("fav_button_${prod.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(30.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.88f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (item.isFavourite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = if (item.isFavourite) "Remove from favourites" else "Save to favourites",
              tint = if (item.isFavourite) DangerRed else Color(0xFF333B38),
              modifier = Modifier.size(16.dp),
            )
          }
        }
        if (item.compareOfferCount > 1) {
          Surface(
            color = EmeraldPrimary.copy(alpha = 0.92f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(8.dp)
              .clickable(enabled = onCompareClick != null) { onCompareClick?.invoke() },
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CompareArrows,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = "Compare ${item.compareOfferCount}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      Column(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ConditionBadge(conditionName = prod.condition)
          if (prod.stockCount <= 0) {
            Text(
              text = "Out of stock",
              style = MaterialTheme.typography.labelSmall,
              color = DangerRed,
            )
          }
        }
        Text(
          text = prod.name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = "${item.shop.neighbourhood} • ${item.shop.name.removeSuffix(" (Demo)")}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        StarRatingRow(rating = item.avgRating, count = item.reviewCount)

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = FormatUtils.formatNaira(prod.priceNgn),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            if (prod.originalPriceNgn != null && prod.originalPriceNgn > prod.priceNgn) {
              Text(
                text = FormatUtils.formatNaira(prod.originalPriceNgn),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textDecoration = TextDecoration.LineThrough,
              )
            }
          }
          IconButton(
            onClick = onAddToCart,
            enabled = prod.stockCount > 0,
            modifier = Modifier.testTag("add_cart_btn_${prod.id}"),
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                  if (prod.stockCount > 0) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.AddShoppingCart,
                contentDescription = "Add ${prod.name} to cart",
                tint = if (prod.stockCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ContactSellerRow(
  phone: String,
  whatsapp: String,
  whatsappMessage: String,
  context: Context,
  modifier: Modifier = Modifier,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Button(
      onClick = { openWhatsAppChat(context, whatsapp, whatsappMessage) },
      colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White),
      shape = RoundedCornerShape(12.dp),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
      modifier = Modifier
        .weight(1f)
        .testTag("whatsapp_seller_button"),
    ) {
      Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
      Text("WhatsApp", style = MaterialTheme.typography.labelLarge)
    }
    OutlinedButton(
      onClick = { openPhoneDialer(context, phone) },
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
      modifier = Modifier
        .weight(1f)
        .testTag("call_seller_button"),
    ) {
      Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(6.dp))
      Text("Call Seller", style = MaterialTheme.typography.labelLarge)
    }
  }
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier
      .fillMaxWidth()
      .padding(32.dp),
  ) {
    Box(
      modifier = Modifier
        .size(68.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(32.dp),
      )
    }
    Spacer(Modifier.height(14.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    Spacer(Modifier.height(6.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(Modifier.height(18.dp))
      Button(
        onClick = onAction,
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
fun ReportDialog(
  targetLabel: String,
  onDismiss: () -> Unit,
  onSubmit: (reason: String, details: String) -> Unit,
) {
  val reasons = listOf("Misleading price", "Fake/wrong condition", "Unresponsive seller", "Suspicious listing", "Other")
  var selectedReason by remember { mutableStateOf(reasons.first()) }
  var details by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Report $targetLabel", style = MaterialTheme.typography.headlineSmall) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Select a reason for review by the SakiMart admin dashboard:",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        reasons.forEach { reason ->
          FilterChip(
            selected = selectedReason == reason,
            onClick = { selectedReason = reason },
            label = { Text(reason) },
          )
        }
        OutlinedTextField(
          value = details,
          onValueChange = { details = it },
          label = { Text("Additional details (optional)") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSubmit(selectedReason, details)
          onDismiss()
        },
        modifier = Modifier.testTag("confirm_report_button"),
      ) {
        Text("Submit Report")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
