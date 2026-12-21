package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
  @PrimaryKey val id: String,
  val name: String,
  val shortName: String,
  val iconKey: String,
  val tintHex: Long,
  val description: String,
  val isEnabled: Boolean = true,
  val sortOrder: Int = 0,
)

@Entity(tableName = "shops")
data class ShopEntity(
  @PrimaryKey val id: String,
  val name: String,
  val ownerName: String,
  val neighbourhood: String,
  val landmark: String,
  val phone: String,
  val whatsapp: String,
  val description: String,
  val openingHours: String,
  val pickupAvailable: Boolean,
  val deliveryAvailable: Boolean,
  val deliveryNote: String,
  val verificationStatus: String, // VerificationStatus.name
  val isApproved: Boolean,
  val isSuspended: Boolean,
  val avatarColorHex: Long,
  val isDemoData: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "products")
data class ProductEntity(
  @PrimaryKey val id: String,
  val shopId: String,
  val categoryId: String,
  val name: String,
  val compareGroupKey: String, // Groups identical/similar items for price comparison
  val specs: String,
  val description: String,
  val condition: String, // ProductCondition.name
  val priceNgn: Long,
  val originalPriceNgn: Long? = null,
  val stockCount: Int,
  val visualKey: String, // Built-in visual preset OR "uri:<content-uri>"
  val popularityScore: Int = 0,
  val isSpecialOffer: Boolean = false,
  val isHiddenByAdmin: Boolean = false,
  val isDemoData: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
  @PrimaryKey val productId: String,
  val quantity: Int,
  val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favourites")
data class FavouriteEntity(
  @PrimaryKey val productId: String,
  val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey val id: String,
  val shopId: String,
  val productId: String,
  val productNameSnapshot: String,
  val unitPriceSnapshot: Long,
  val quantity: Int,
  val totalNgn: Long,
  val deliveryOption: String, // DeliveryOption.name
  val paymentMethod: String, // PaymentMethod.name
  val customerName: String,
  val customerPhone: String,
  val customerNeighbourhood: String,
  val customerLandmark: String,
  val note: String,
  val status: String, // OrderStatus.name
  val statusHistorySerialized: String, // status|note|timestamp;;...
  val hasReviewed: Boolean = false,
  val isDemoData: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reviews")
data class ReviewEntity(
  @PrimaryKey val id: String,
  val productId: String,
  val shopId: String,
  val orderId: String,
  val reviewerName: String,
  val rating: Int,
  val comment: String,
  val isDemoSeed: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reports")
data class ReportEntity(
  @PrimaryKey val id: String,
  val targetType: String, // ReportTargetType.name
  val targetId: String,
  val targetName: String,
  val reason: String,
  val details: String,
  val status: String, // ReportStatus.name
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "customer_profile")
data class CustomerProfileEntity(
  @PrimaryKey val id: Int = 1,
  val fullName: String,
  val phone: String,
  val neighbourhood: String,
  val landmark: String,
  val activeRole: String, // UserRole.name
  val activeMerchantShopId: String,
)

@Entity(tableName = "platform_settings")
data class PlatformSettingEntity(
  @PrimaryKey val id: Int = 1,
  val marketplaceName: String = "SakiMart",
  val defaultTown: String = "Saki, Oyo State",
  val noticeBanner: String = "Pay on pickup or confirm local delivery fees directly with the seller before sending money.",
  val allowNewMerchantRegistration: Boolean = true,
  val requireAdminApprovalForShops: Boolean = true,
)
