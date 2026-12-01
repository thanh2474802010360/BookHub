package vn.edu.vlu.bookhub.data.local
import android.content.Context
import androidx.room.*
@Database(entities = [BookEntity::class, FavoriteEntity::class, CartEntity::class, OrderEntity::class, OrderItemEntity::class], version = 1, exportSchema = true)
abstract class BookDatabase : RoomDatabase() {
 abstract fun dao(): BookDao
 companion object {
  @Volatile private var instance: BookDatabase? = null
  fun get(context: Context): BookDatabase = instance ?: synchronized(this) {
   instance ?: Room.databaseBuilder(context.applicationContext, BookDatabase::class.java, "bookhub.db").build().also { instance = it }
  }
 }
}
