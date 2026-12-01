package vn.edu.vlu.bookhub.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface BookDao {
 @Query("SELECT * FROM books ORDER BY title COLLATE NOCASE") fun observeBooks(): Flow<List<BookEntity>>
 @Query("SELECT COUNT(*) FROM books") suspend fun countBooks(): Int
 @Query("SELECT * FROM books WHERE id = :id") suspend fun getBook(id: Int): BookEntity?
 @Upsert suspend fun upsertBooks(books: List<BookEntity>)
 @Query("UPDATE books SET active = 0") suspend fun archiveBooks()
 @Query("SELECT bookId FROM favorites WHERE uid = :uid") fun observeFavorites(uid: String): Flow<List<Int>>
 @Query("SELECT COUNT(*) FROM favorites WHERE uid = :uid AND bookId = :id") suspend fun hasFavorite(uid: String, id: Int): Int
 @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addFavorite(item: FavoriteEntity)
 @Query("DELETE FROM favorites WHERE uid = :uid AND bookId = :id") suspend fun removeFavorite(uid: String, id: Int)
 @Query("SELECT books.*, cart.quantity FROM books JOIN cart ON books.id = cart.bookId WHERE cart.uid = :uid ORDER BY books.title") fun observeCart(uid: String): Flow<List<CartLine>>
 @Query("SELECT books.*, cart.quantity FROM books JOIN cart ON books.id = cart.bookId WHERE cart.uid = :uid ORDER BY books.id") suspend fun cartNow(uid: String): List<CartLine>
 @Query("SELECT quantity FROM cart WHERE uid = :uid AND bookId = :id") suspend fun quantity(uid: String, id: Int): Int?
 @Upsert suspend fun putCart(item: CartEntity)
 @Query("DELETE FROM cart WHERE uid = :uid AND bookId = :id") suspend fun removeCart(uid: String, id: Int)
 @Query("DELETE FROM cart WHERE uid = :uid") suspend fun clearCart(uid: String)
 @Query("SELECT * FROM orders WHERE uid = :uid ORDER BY createdAt DESC") fun observeOrders(uid: String): Flow<List<OrderEntity>>
 @Query("SELECT * FROM orders WHERE uid = :uid AND orderId = :id") suspend fun order(uid: String, id: String): OrderEntity?
 @Query("SELECT * FROM order_items WHERE orderId = :id ORDER BY titleSnapshot") suspend fun orderItems(id: String): List<OrderItemEntity>
 @Insert suspend fun insertOrder(order: OrderEntity)
 @Insert suspend fun insertItems(items: List<OrderItemEntity>)
}
