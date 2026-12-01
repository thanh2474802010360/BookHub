package vn.edu.vlu.bookhub
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.room.Room
import android.content.Context
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import vn.edu.vlu.bookhub.data.BookRepository
import vn.edu.vlu.bookhub.data.local.*
import vn.edu.vlu.bookhub.data.remote.*
@RunWith(AndroidJUnit4::class)
class CheckoutIntegrationTest {
 private lateinit var db: BookDatabase
 private lateinit var repo: BookRepository
 private val dto = BookDto(1342, "Pride and Prejudice", listOf(AuthorDto("Jane Austen")), emptyList(), emptyMap(), emptyList())
 @Before fun setup() {
  val c = ApplicationProvider.getApplicationContext<Context>()
  db = Room.inMemoryDatabaseBuilder(c, BookDatabase::class.java).build()
  val fake = object: BookApi {
   override suspend fun books(page: Int, languages: String) = BooksResponse(listOf(dto))
   override suspend fun book(id: Int) = dto
  }
  repo = BookRepository(c, db, fake)
 }
 @After fun close() { db.close() }
 @Test fun checkoutIsAtomicAndIsolatedByUid() = runBlocking {
  db.dao().upsertBooks(listOf(dto.entity()))
  repo.add("A", 1342); repo.add("A", 1342); repo.add("B", 1342)
  val id = repo.checkout("A", "Tung", "0901234567", "123 ABC") { }
  assertTrue(db.dao().cartNow("A").isEmpty())
  assertEquals(1, db.dao().cartNow("B").single().quantity)
  assertNull(repo.order("B", id))
  val (order, items) = requireNotNull(repo.order("A", id))
  assertEquals(2, items.single().quantity); assertEquals(dto.entity().priceVnd * 2, order.totalVnd)
  db.dao().upsertBooks(listOf(dto.entity().copy(priceVnd = 1)))
  assertEquals(dto.entity().priceVnd, requireNotNull(repo.order("A", id)).second.single().unitPriceVnd)
  try { repo.checkout("A", "Tung", "0901234567", "123 ABC") { }; fail("Empty cart must fail") } catch (_: IllegalStateException) { }
 }
 @Test fun accountVerificationFailureKeepsCart() = runBlocking {
  db.dao().upsertBooks(listOf(dto.entity())); repo.add("A", 1342)
  try { repo.checkout("A", "Tung", "0901234567", "123 ABC") { error("Expired token") }; fail() } catch (_: IllegalStateException) { }
  assertEquals(1, db.dao().cartNow("A").size)
 }
}
