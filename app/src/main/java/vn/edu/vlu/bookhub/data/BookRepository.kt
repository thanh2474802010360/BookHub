package vn.edu.vlu.bookhub.data
import android.content.Context
import androidx.room.withTransaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.edu.vlu.bookhub.data.local.*
import vn.edu.vlu.bookhub.data.remote.BookApi
import java.util.UUID

// Kết quả tải 1 trang: số sách nhận được và còn trang sau hay không
data class PageResult(val count: Int, val hasNext: Boolean)
class BookRepository(private val context: Context, private val db: BookDatabase, private val api: BookApi = BookApi.instance) {
 val dao = db.dao()
 private val seedLock = Mutex()
 suspend fun seed() = seedLock.withLock {
  withContext(Dispatchers.IO) {
   if (dao.countBooks() == 0) {
    val json = context.assets.open("books_seed.json").bufferedReader().use { it.readText() }
    val books: List<BookEntity> = Gson().fromJson(json, object : TypeToken<List<BookEntity>>() {}.type)
    db.withTransaction { if (dao.countBooks() == 0) dao.upsertBooks(books) }
   }
  }
 }
 // Tải lại từ đầu (trang 1): đánh dấu sách cũ là không hoạt động rồi lưu sách mới
 suspend fun refresh(): PageResult {
  val response = api.books(page = 1)
  val books = response.results.map { it.entity() }
  require(books.isNotEmpty()) { "API không có sách. Danh mục đã lưu được giữ nguyên." }
  db.withTransaction {
   dao.archiveBooks()
   dao.upsertBooks(books)
  }
  return PageResult(books.size, response.next != null)
 }

 // Tải thêm trang tiếp theo: chỉ thêm sách, không xoá sách đã có
 suspend fun loadPage(page: Int): PageResult {
  val response = api.books(page = page)
  val books = response.results.map { it.entity() }
  dao.upsertBooks(books)
  return PageResult(books.size, response.next != null)
 }
 suspend fun favorite(uid: String, id: Int) = db.withTransaction {
  if (dao.hasFavorite(uid, id) > 0) dao.removeFavorite(uid, id) else dao.addFavorite(FavoriteEntity(uid, id))
 }
 suspend fun add(uid: String, id: Int) = db.withTransaction {
  check(dao.getBook(id) != null) { "Không tìm thấy sách" }
  val qty = dao.quantity(uid, id) ?: 0
  check(qty < 10) { "Mỗi sách tối đa 10 cuốn" }
  dao.putCart(CartEntity(uid, id, qty + 1))
 }
 suspend fun change(uid: String, id: Int, delta: Int) = db.withTransaction {
  val qty = dao.quantity(uid, id) ?: return@withTransaction
  val updated = qty + delta
  if (updated in 1..10) dao.putCart(CartEntity(uid, id, updated))
 }
 // All network requests finish before the transaction; no network lock is held in Room.
 suspend fun checkout(uid: String, name: String, phone: String, address: String, verify: suspend () -> Unit): String {
  Rules.validateRecipient(name, phone, address)?.let { error(it) }
  verify()
  val original = dao.cartNow(uid)
  check(original.isNotEmpty()) { "Giỏ hàng đang trống" }
  val fresh = original.map { api.book(it.book.id).entity() }
  verify()
  val pricesChanged = original.any { old -> fresh.first { it.id == old.book.id }.priceVnd != old.book.priceVnd }
  if (pricesChanged) {
   dao.upsertBooks(fresh)
   error("Giá sách đã thay đổi. Hãy kiểm tra tổng tiền mới và xác nhận lại.")
  }
  val id = UUID.randomUUID().toString()
  db.withTransaction {
   val lines = dao.cartNow(uid)
   check(lines.map { it.book.id to it.quantity } == original.map { it.book.id to it.quantity }) { "Giỏ hàng đã thay đổi. Vui lòng kiểm tra lại." }
   check(lines.all { l -> fresh.first { it.id == l.book.id }.priceVnd == l.book.priceVnd }) { "Giá vừa thay đổi, vui lòng xác nhận lại" }
   val total = Rules.total(lines.map { it.book.priceVnd to it.quantity })
   dao.insertOrder(OrderEntity(id, uid, System.currentTimeMillis(), name.trim(), phone.trim(), address.trim(), total))
   dao.insertItems(lines.map { OrderItemEntity(id, it.book.id, it.book.title, it.book.imageUrl, it.book.priceVnd, it.quantity) })
   dao.clearCart(uid)
  }
  return id
 }
 suspend fun order(uid: String, id: String): Pair<OrderEntity, List<OrderItemEntity>>? = db.withTransaction {
  val order = dao.order(uid, id) ?: return@withTransaction null
  order to dao.orderItems(id)
 }
}
