package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {
  // Categories
  @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
  fun observeCategories(): Flow<List<CategoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCategories(items: List<CategoryEntity>)

  @Update
  suspend fun updateCategory(item: CategoryEntity)

  @Query("SELECT COUNT(*) FROM categories")
  suspend fun countCategories(): Int

  // Shops
  @Query("SELECT * FROM shops ORDER BY createdAt DESC")
  fun observeShops(): Flow<List<ShopEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertShop(shop: ShopEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertShops(shops: List<ShopEntity>)

  @Update
  suspend fun updateShop(shop: ShopEntity)

  // Products
  @Query("SELECT * FROM products ORDER BY createdAt DESC")
  fun observeProducts(): Flow<List<ProductEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProduct(product: ProductEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProducts(products: List<ProductEntity>)

  @Update
  suspend fun updateProduct(product: ProductEntity)

  @Query("DELETE FROM products WHERE id = :id")
  suspend fun deleteProductById(id: String)

  // Cart
  @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
  fun observeCart(): Flow<List<CartItemEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCartItem(item: CartItemEntity)

  @Query("DELETE FROM cart_items WHERE productId = :productId")
  suspend fun removeCartItem(productId: String)

  @Query("DELETE FROM cart_items")
  suspend fun clearCart()

  // Favourites
  @Query("SELECT * FROM favourites ORDER BY savedAt DESC")
  fun observeFavourites(): Flow<List<FavouriteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addFavourite(item: FavouriteEntity)

  @Query("DELETE FROM favourites WHERE productId = :productId")
  suspend fun removeFavourite(productId: String)

  // Orders
  @Query("SELECT * FROM orders ORDER BY createdAt DESC")
  fun observeOrders(): Flow<List<OrderEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrders(orders: List<OrderEntity>)

  @Update
  suspend fun updateOrder(order: OrderEntity)

  // Reviews
  @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
  fun observeReviews(): Flow<List<ReviewEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReview(review: ReviewEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReviews(reviews: List<ReviewEntity>)

  // Reports
  @Query("SELECT * FROM reports ORDER BY createdAt DESC")
  fun observeReports(): Flow<List<ReportEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertReport(report: ReportEntity)

  @Update
  suspend fun updateReport(report: ReportEntity)

  // Profile
  @Query("SELECT * FROM customer_profile WHERE id = 1")
  fun observeProfile(): Flow<CustomerProfileEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProfile(profile: CustomerProfileEntity)

  // Platform settings
  @Query("SELECT * FROM platform_settings WHERE id = 1")
  fun observeSettings(): Flow<PlatformSettingEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSettings(settings: PlatformSettingEntity)

  // Reset helpers
  @Query("DELETE FROM categories")
  suspend fun clearCategories()

  @Query("DELETE FROM shops")
  suspend fun clearShops()

  @Query("DELETE FROM products")
  suspend fun clearProducts()

  @Query("DELETE FROM favourites")
  suspend fun clearFavourites()

  @Query("DELETE FROM orders")
  suspend fun clearOrders()

  @Query("DELETE FROM reviews")
  suspend fun clearReviews()

  @Query("DELETE FROM reports")
  suspend fun clearReports()
}
