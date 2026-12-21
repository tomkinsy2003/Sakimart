package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    CategoryEntity::class,
    ShopEntity::class,
    ProductEntity::class,
    CartItemEntity::class,
    FavouriteEntity::class,
    OrderEntity::class,
    ReviewEntity::class,
    ReportEntity::class,
    CustomerProfileEntity::class,
    PlatformSettingEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun marketplaceDao(): MarketplaceDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "sakimart_local_demo.db",
        ).build()
        INSTANCE = instance
        instance
      }
    }
  }
}
