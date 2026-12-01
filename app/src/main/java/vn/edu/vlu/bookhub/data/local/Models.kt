package vn.edu.vlu.bookhub.data.local
import androidx.room.*
@Entity(tableName = "books")
data class BookEntity(@PrimaryKey val id: Int, val title: String, val author: String, val category: String, val priceVnd: Long, val description: String, val imageUrl: String, val active: Boolean = true)
@Entity(tableName = "favorites", primaryKeys = ["uid", "bookId"], indices = [Index("bookId")])
data class FavoriteEntity(val uid: String, val bookId: Int)
@Entity(tableName = "cart", primaryKeys = ["uid", "bookId"], indices = [Index("bookId")])
data class CartEntity(val uid: String, val bookId: Int, val quantity: Int)
@Entity(tableName = "orders", indices = [Index("uid")])
data class OrderEntity(@PrimaryKey val orderId: String, val uid: String, val createdAt: Long, val recipientName: String, val phone: String, val address: String, val totalVnd: Long)
@Entity(tableName = "order_items", primaryKeys = ["orderId", "bookId"], foreignKeys = [ForeignKey(entity = OrderEntity::class, parentColumns = ["orderId"], childColumns = ["orderId"], onDelete = ForeignKey.CASCADE)])
data class OrderItemEntity(val orderId: String, val bookId: Int, val titleSnapshot: String, val imageSnapshot: String, val unitPriceVnd: Long, val quantity: Int)
data class CartLine(@Embedded val book: BookEntity, val quantity: Int)
