package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ----------------------------------------------------------------
// 1. Entities
// ----------------------------------------------------------------

@Entity(tableName = "advertisements")
data class AdEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val price: Double,
    val category: String,
    val city: String,
    val imageUrl: String,
    val sellerName: String,
    val sellerPhone: String,
    val isFeatured: Boolean = false,
    val status: String = "ACTIVE", // ACTIVE, PENDING, SOLD
    val dateAdded: Long = System.currentTimeMillis(),
    val viewsCount: Int = 0
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatPartner: String, // The seller name or buyer name
    val adId: Int,
    val adTitle: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val adId: Int,
    val adTitle: String,
    val adPrice: Double,
    val imageUrl: String,
    val buyerName: String,
    val buyerPhone: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val orderDate: Long = System.currentTimeMillis(),
    val status: String = "PROCESSING" // PROCESSING, SHIPPED, DELIVERED
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val username: String,
    val password: String,
    val phone: String,
    val isAdmin: Boolean = false,
    val balance: Double = 50000.0
)

// ----------------------------------------------------------------
// 2. DAOs
// ----------------------------------------------------------------

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM advertisements ORDER BY dateAdded DESC")
    fun getAllAds(): Flow<List<AdEntity>>

    @Query("SELECT * FROM advertisements WHERE status = 'ACTIVE' ORDER BY dateAdded DESC")
    fun getActiveAds(): Flow<List<AdEntity>>

    @Query("SELECT * FROM advertisements WHERE isFeatured = 1 AND status = 'ACTIVE' LIMIT 5")
    fun getFeaturedAds(): Flow<List<AdEntity>>

    @Query("SELECT * FROM advertisements WHERE id = :id")
    suspend fun getAdById(id: Int): AdEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAd(ad: AdEntity): Long

    @Update
    suspend fun updateAd(ad: AdEntity)

    @Delete
    suspend fun deleteAd(ad: AdEntity)

    @Query("UPDATE advertisements SET viewsCount = viewsCount + 1 WHERE id = :id")
    suspend fun incrementViews(id: Int)

    // User Profile persistence queries
    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    // Chat / Messages queries
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE chatPartner = :partner ORDER BY timestamp ASC")
    fun getMessagesForPartner(partner: String): Flow<List<MessageEntity>>

    @Query("SELECT chatPartner, adTitle, MAX(timestamp) as maxTime, text FROM messages GROUP BY chatPartner ORDER BY maxTime DESC")
    fun getInactiveChatsList(): Flow<List<ChatInboxItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // Orders Queries
    @Query("SELECT * FROM orders ORDER BY orderDate DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long
}

// Custom data class for grouping the inbox chats
data class ChatInboxItem(
    val chatPartner: String,
    val adTitle: String,
    val maxTime: Long,
    val text: String
)

// ----------------------------------------------------------------
// 3. Database
// ----------------------------------------------------------------

@Database(entities = [AdEntity::class, MessageEntity::class, OrderEntity::class, UserEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marketplaceDao(): MarketplaceDao
}
