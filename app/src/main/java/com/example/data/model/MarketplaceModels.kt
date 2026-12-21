package com.example.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class UserRole(val label: String) {
  CUSTOMER("Customer"),
  MERCHANT("Merchant"),
  ADMIN("Admin"),
}

enum class ProductCondition(val label: String) {
  NEW("Brand New"),
  UK_USED("Fairly Used"),
  REFURBISHED("Refurbished"),
}

enum class VerificationStatus(val label: String) {
  PENDING("Pending Review"),
  DEMO_VERIFIED("Demo Verified"),
  SUSPENDED("Suspended"),
}

enum class DeliveryOption(val label: String, val description: String) {
  SHOP_PICKUP("Shop Pickup", "Collect directly at the merchant's shop in Saki"),
  LOCAL_DELIVERY("Local Delivery", "Merchant-arranged rider within Saki (confirm fee)"),
  ARRANGE_WITH_SELLER("Arrange with Seller", "Call or WhatsApp seller to agree on handoff"),
}

enum class PaymentMethod(val label: String, val subtitle: String) {
  PAY_ON_PICKUP("Pay on Pickup", "Inspect item in shop before paying cash or transfer"),
  PAY_ON_DELIVERY("Pay on Delivery", "Only available where the seller confirms local delivery"),
  DIRECT_ARRANGEMENT("Direct with Merchant", "Arrange bank transfer or cash directly with the shop"),
}

enum class OrderStatus(val label: String) {
  PENDING("Pending Seller"),
  ACCEPTED("Accepted"),
  READY_FOR_PICKUP("Ready / Dispatched"),
  COMPLETED("Completed"),
  REJECTED("Rejected"),
  CANCELLED("Cancelled"),
}

enum class ReportTargetType(val label: String) {
  PRODUCT("Product Listing"),
  SHOP("Merchant Shop"),
}

enum class ReportStatus(val label: String) {
  OPEN("Open"),
  REVIEWED("Reviewed"),
  DISMISSED("Dismissed"),
}

enum class SortOption(val label: String) {
  POPULAR("Most Popular"),
  LOWEST_PRICE("Lowest Price"),
  HIGHEST_PRICE("Highest Price"),
  NEWEST("Newest Listings"),
}

object SakiLocations {
  val ALL_TOWN = "All Saki"
  val neighbourhoods = listOf(
    "Oke-Ogun",
    "Challenge",
    "Mokola",
    "Apinnite",
    "Sango",
    "Kinikini",
    "Isale-Taba",
    "Odo-Oba",
    "Oge",
    "Iya",
    "Kajola",
    "Saki West Secretariat Area",
    "Baptist Medical Centre Junction",
    "Gedu",
  )
}

data class OrderTimelineEntry(
  val status: OrderStatus,
  val note: String,
  val timestamp: Long,
)

data class SearchFilters(
  val query: String = "",
  val categoryId: String? = null,
  val condition: ProductCondition? = null,
  val neighbourhood: String? = null,
  val shopId: String? = null,
  val inStockOnly: Boolean = false,
  val minRating: Float = 0f,
  val maxPriceNgn: Long? = null,
  val sortOption: SortOption = SortOption.POPULAR,
) {
  val activeCount: Int
    get() = listOf(
      categoryId != null,
      condition != null,
      neighbourhood != null,
      shopId != null,
      inStockOnly,
      minRating > 0f,
      maxPriceNgn != null,
    ).count { it }
}

object FormatUtils {
  private val nairaFormatter: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale.US).apply {
      maximumFractionDigits = 0
      minimumFractionDigits = 0
    }
  }

  fun formatNaira(amount: Long): String = "₦${nairaFormatter.format(amount)}"

  fun formatDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd MMM, h:mm a", Locale.US)
    return formatter.format(Date(timestamp))
  }

  fun formatShortDate(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return formatter.format(Date(timestamp))
  }

  fun sanitizePhoneForWhatsApp(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    return when {
      digits.startsWith("234") -> digits
      digits.startsWith("0") && digits.length >= 10 -> "234${digits.drop(1)}"
      else -> digits
    }
  }
}
