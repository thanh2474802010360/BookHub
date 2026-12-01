package vn.edu.vlu.bookhub.ui
import android.app.Application
import androidx.lifecycle.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import vn.edu.vlu.bookhub.BookHubApp
import vn.edu.vlu.bookhub.data.*
import vn.edu.vlu.bookhub.data.local.*
import com.google.firebase.auth.FirebaseAuthException
import java.io.IOException
import retrofit2.HttpException

sealed interface UiEvent {
 data class Message(val text: String): UiEvent
 data class Ordered(val id: String): UiEvent
}
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
 private val app = application as BookHubApp
 private val repo = app.books
 val auth = app.auth
 val session = auth.session
 private val channel = Channel<UiEvent>(Channel.BUFFERED)
 val events = channel.receiveAsFlow()
 val loading = MutableStateFlow(false)
 val authBusy = MutableStateFlow(false)
 val checkoutBusy = MutableStateFlow(false)
 val status = MutableStateFlow("Danh mục mẫu có sẵn • Giá bán mô phỏng")
 // Trang sẽ tải tiếp theo; null = chưa làm mới lần nào hoặc đã hết trang
 private var nextPage: Int? = null
 val query = MutableStateFlow("")
 val category = MutableStateFlow("Tất cả")
 val categories = listOf("Tất cả", "Văn học", "Thiếu nhi", "Trinh thám", "Khoa học viễn tưởng", "Triết học")
 val books = repo.dao.observeBooks().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
 val favorites = session.flatMapLatest { s -> s?.let { repo.dao.observeFavorites(it.uid) } ?: flowOf(emptyList()) }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
 val cart = session.flatMapLatest { s -> s?.let { repo.dao.observeCart(it.uid) } ?: flowOf(emptyList()) }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
 val orders = session.flatMapLatest { s -> s?.let { repo.dao.observeOrders(it.uid) } ?: flowOf(emptyList()) }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
 init { viewModelScope.launch { try { repo.seed() } catch (e: Exception) { failure(e) } } }
 private suspend fun failure(e: Exception) {
  if (e is CancellationException) throw e

  android.util.Log.e("BookHubError", "Thao tác thất bại", e)

  val message = when (e) {
   is java.net.SocketTimeoutException ->
    "Máy chủ phản hồi quá lâu. Vui lòng thử lại. Giỏ hàng vẫn được giữ nguyên."

   is IOException ->
    "Không kết nối được máy chủ. Vui lòng kiểm tra mạng và thử lại."

   is HttpException ->
    "Máy chủ trả lỗi ${e.code()}. Vui lòng thử lại."

   is FirebaseAuthException -> when (e.errorCode) {
    "ERROR_EMAIL_ALREADY_IN_USE" ->
     "Email đã được đăng ký"

    "ERROR_WEAK_PASSWORD" ->
     "Mật khẩu chưa đủ mạnh"

    "ERROR_INVALID_EMAIL" ->
     "Email không hợp lệ"

    "ERROR_TOO_MANY_REQUESTS" ->
     "Quá nhiều lần thử. Vui lòng thử lại sau."

    else ->
     "Không xác thực được. Kiểm tra email, mật khẩu và cấu hình Email/Password."
   }

   else -> e.message ?: "Có lỗi xảy ra, vui lòng thử lại"
  }

  channel.send(UiEvent.Message(message))
 }
 fun message(text: String) { viewModelScope.launch { channel.send(UiEvent.Message(text)) } }
 private fun action(block: suspend (String) -> Unit) {
  val uid = session.value?.uid ?: return
  viewModelScope.launch { try { block(uid) } catch (e: Exception) { failure(e) } }
 }
 fun refresh() {
  if (loading.value) return
  loading.value = true
  viewModelScope.launch {
   try {
    repo.seed()
    val result = repo.refresh()
    nextPage = if (result.hasNext) 2 else null
    status.value = "Đã cập nhật ${result.count} sách từ Gutendex • Giá mô phỏng"
   }   catch (e: Exception) { status.value = "Cập nhật thất bại • Đang hiển thị dữ liệu đã lưu"; failure(e) }
   finally { loading.value = false }
  }
 }
 // Tải thêm trang sau khi người dùng cuộn tới cuối danh sách
 fun loadMore() {
  val page = nextPage ?: return   // chưa làm mới hoặc hết trang thì thôi
  if (loading.value) return       // đang tải thì không gọi thêm
  loading.value = true
  viewModelScope.launch {
   try {
    val result = repo.loadPage(page)
    nextPage = if (result.hasNext) page + 1 else null
    status.value = "Đã tải thêm trang $page (${result.count} sách) • Giá mô phỏng"
   } catch (e: Exception) {
    failure(e)
   } finally {
    loading.value = false
   }
  }
 }
 fun favorite(id: Int) = action { repo.favorite(it, id) }
 fun add(id: Int) = action { repo.add(it, id); channel.send(UiEvent.Message("Đã thêm vào giỏ hàng")) }
 fun change(id: Int, delta: Int) { if (!checkoutBusy.value) action { repo.change(it, id, delta) } }
 fun remove(id: Int) { if (!checkoutBusy.value) action { repo.dao.removeCart(it, id) } }
 fun signIn(email: String, password: String, register: Boolean, remember: Boolean) {
  if (authBusy.value) return
  val mail = email.trim()
  if (!android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches()) { message("Nhập email hợp lệ"); return }
  if (password.length < 6) { message("Mật khẩu cần ít nhất 6 ký tự"); return }
  authBusy.value = true
  viewModelScope.launch {
   try { auth.signIn(mail, password, register); auth.remember(mail, remember) }
   catch (e: Exception) { failure(e) }
   finally { authBusy.value = false }
  }
 }
 fun reset(email: String) {
  if (authBusy.value) return
  if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) { message("Nhập email trước khi đặt lại mật khẩu"); return }
  authBusy.value = true
  viewModelScope.launch {
   try { auth.resetPassword(email.trim()); channel.send(UiEvent.Message("Đã gửi yêu cầu đặt lại mật khẩu. Kiểm tra hộp thư.")) }
   catch (e: Exception) { failure(e) }
   finally { authBusy.value = false }
  }
 }
 fun logout() { if (!checkoutBusy.value) { query.value = ""; category.value = "Tất cả"; auth.logout() } }
 fun checkout(name: String, phone: String, address: String) {
  if (checkoutBusy.value) return
  val uid = session.value?.uid ?: return
  Rules.validateRecipient(name, phone, address)?.let { message(it); return }
  checkoutBusy.value = true
  viewModelScope.launch {
   try {
    val id = repo.checkout(uid, name, phone, address) { auth.verify(uid) }
    channel.send(UiEvent.Ordered(id))
   } catch (e: Exception) { failure(e) }
   finally { checkoutBusy.value = false }
  }
 }
 suspend fun order(id: String): Pair<OrderEntity, List<OrderItemEntity>>? = session.value?.let { repo.order(it.uid, id) }
}
