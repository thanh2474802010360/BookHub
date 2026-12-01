package vn.edu.vlu.bookhub.data
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

data class Session(val uid: String, val email: String, val demo: Boolean)
@Suppress("DEPRECATION")
class AuthRepository(context: Context) {
 private val firebase: FirebaseAuth? = runCatching {
  val app = FirebaseApp.getApps(context).firstOrNull() ?: FirebaseApp.initializeApp(context)
  app?.let { FirebaseAuth.getInstance(it) }
 }.getOrNull()
 // Only the email preference is stored here; Firebase manages its own credentials.
 private val secure = runCatching {
  val key = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
  EncryptedSharedPreferences.create(context, "bookhub_secure", key, EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
 }.getOrNull()
 private fun current(): Session? = firebase?.currentUser?.let { Session(it.uid, it.email.orEmpty(), false) }
 private val mutableSession = MutableStateFlow(current())
 val session = mutableSession.asStateFlow()
 val configured: Boolean get() = firebase != null
 val encryptionAvailable: Boolean get() = secure != null
 val rememberedEmail: String get() = secure?.getString("email", "").orEmpty()
 init { firebase?.addAuthStateListener { if (mutableSession.value?.demo != true) mutableSession.value = current() } }
 fun remember(email: String, enabled: Boolean) { secure?.edit()?.apply { if (enabled) putString("email", email) else remove("email") }?.apply() }
 suspend fun signIn(email: String, password: String, register: Boolean) {
  val auth = firebase ?: error("Chưa có cấu hình Firebase. Thêm app/google-services.json rồi Sync và chạy lại.")
  if (register) auth.createUserWithEmailAndPassword(email, password).await() else auth.signInWithEmailAndPassword(email, password).await()
  mutableSession.value = current()
 }
 suspend fun resetPassword(email: String) { (firebase ?: error("Chưa cấu hình Firebase")).sendPasswordResetEmail(email).await() }
 suspend fun verify(uid: String) {
  val session = mutableSession.value ?: error("Vui lòng đăng nhập lại")
  check(session.uid == uid) { "Tài khoản đã thay đổi" }
  if (!session.demo) {
   val user = firebase?.currentUser ?: error("Phiên đăng nhập đã hết")
   user.getIdToken(true).await()
   check(user.uid == uid)
  }
 }
 fun demo() { firebase?.signOut(); mutableSession.value = Session("demo-local-v1", "demo@bookhub.local", true) }
 fun logout() { firebase?.signOut(); mutableSession.value = null }
}
