package vn.edu.vlu.bookhub.data.remote

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import vn.edu.vlu.bookhub.data.local.BookEntity
import java.io.IOException
import java.util.concurrent.TimeUnit

data class AuthorDto(val name: String? = null)
data class BookDto(val id: Int, val title: String?, val authors: List<AuthorDto>?, val subjects: List<String>?, val formats: Map<String, String>?, val summaries: List<String>?) {
 fun entity(): BookEntity {
  require(id > 0 && !title.isNullOrBlank()) { "API trả dữ liệu sách không hợp lệ" }
  val subject = subjects.orEmpty().joinToString(" ").lowercase()
  val category = when {
   "detective" in subject || "mystery" in subject -> "Trinh thám"
   "science fiction" in subject -> "Khoa học viễn tưởng"
   "children" in subject || "fairy" in subject || "juvenile" in subject -> "Thiếu nhi"
   "philosophy" in subject || "political science" in subject -> "Triết học"
   else -> "Văn học"
  }
  val author = authors.orEmpty().mapNotNull { it.name }.joinToString().ifBlank { "Chưa rõ tác giả" }
  val description = summaries.orEmpty().firstOrNull()?.take(4000) ?: "${title.orEmpty()} — tác phẩm của $author. Dữ liệu sách từ Project Gutenberg qua Gutendex."
  return BookEntity(id, title.orEmpty(), author, category, demoPrice(id), description, formats?.get("image/jpeg")?.takeIf { it.startsWith("https://") } ?: "https://www.gutenberg.org/cache/epub/$id/pg$id.cover.medium.jpg")
 }
}
fun demoPrice(id: Int): Long = 49000L + (id % 12) * 10000L

data class BooksResponse(val results: List<BookDto>, val next: String? = null)

/**
 * Tự động thử lại khi Gutendex chậm (timeout) hoặc trả lỗi 5xx.
 * Gutendex là API miễn phí, có lúc phản hồi rất chậm nên thử lại giúp tăng khả năng thành công.
 */
private class RetryInterceptor(private val maxRetries: Int = 2) : Interceptor {
 override fun intercept(chain: Interceptor.Chain): Response {
  var attempt = 0
  while (true) {
   try {
    val response = chain.proceed(chain.request())
    // Lỗi phía server (5xx): đóng response cũ rồi thử lại
    if (response.code() in 500..599 && attempt < maxRetries) {     response.close()
     attempt++
     Thread.sleep(1500L * attempt) // chờ 1,5s rồi 3s trước khi thử lại
     continue
    }
    return response
   } catch (e: IOException) {
    // Người dùng đã rời màn hình (huỷ yêu cầu) hoặc đã hết lượt thử thì báo lỗi luôn
    if (chain.call().isCanceled() || attempt >= maxRetries) throw e
    attempt++
    Thread.sleep(1500L * attempt)
   }
  }
 }
}

/** Gắn User-Agent giống trình duyệt để Gutendex/Gutenberg không chặn yêu cầu. */
private class UserAgentInterceptor : Interceptor {
 override fun intercept(chain: Interceptor.Chain): Response =
  chain.proceed(chain.request().newBuilder().header("User-Agent", "Mozilla/5.0 (Linux; Android 14) BookHub/1.0").build())
}

interface BookApi {
 @GET("books/") suspend fun books(@Query("page") page: Int = 1, @Query("languages") languages: String = "en"): BooksResponse
 @GET("books/{id}/") suspend fun book(@Path("id") id: Int): BookDto
 companion object {
  val instance: BookApi by lazy {
   val client = OkHttpClient.Builder()
    .addInterceptor(UserAgentInterceptor())
    .addInterceptor(RetryInterceptor(maxRetries = 2)) // tổng cộng tối đa 3 lần gọi
    .connectTimeout(20, TimeUnit.SECONDS)
    .readTimeout(40, TimeUnit.SECONDS)               // mỗi lần gọi chờ tối đa 40s
    .callTimeout(150, TimeUnit.SECONDS)              // tổng thời gian kể cả thử lại
    .build()
   Retrofit.Builder().baseUrl("https://gutendex.com/").client(client).addConverterFactory(GsonConverterFactory.create()).build().create(BookApi::class.java)
  }
 }
}