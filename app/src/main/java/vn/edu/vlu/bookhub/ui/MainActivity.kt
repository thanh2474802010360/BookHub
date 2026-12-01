package vn.edu.vlu.bookhub.ui
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.databinding.ActivityMainBinding

class MainActivity: AppCompatActivity() {
 private lateinit var binding: ActivityMainBinding
 private val vm: MainViewModel by viewModels()
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  binding = ActivityMainBinding.inflate(layoutInflater)
  setContentView(binding.root)
  ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
   val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
   view.setPadding(bars.left, bars.top, bars.right, bars.bottom); insets
  }
  binding.bottomNav.setOnItemSelectedListener {
   if (vm.session.value == null) return@setOnItemSelectedListener false
   val screen = when (it.itemId) {
    R.id.nav_books -> BooksFragment()
    R.id.nav_favorites -> BooksFragment().apply { arguments = Bundle().apply { putBoolean("favorites", true) } }
    R.id.nav_cart -> CartFragment()
    else -> ProfileFragment()
   }
   root(screen); true
  }
  binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
  supportFragmentManager.addOnBackStackChangedListener { toolbar() }
  lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) {
   launch { vm.session.collect { s ->
    binding.bottomNav.visibility = if (s == null) View.GONE else View.VISIBLE
    // Màn hình đăng nhập đã có logo riêng nên ẩn thanh tiêu đề để không bị lặp chữ "BookHub"
    binding.toolbar.visibility = if (s == null) View.GONE else View.VISIBLE
    val current = supportFragmentManager.findFragmentById(R.id.container)
    if (s == null && current !is AuthFragment) root(AuthFragment())
    else if (s != null && (current == null || current is AuthFragment)) { binding.bottomNav.selectedItemId = R.id.nav_books }
    toolbar()
   } }
   launch { vm.events.collect { event -> when (event) {
    is UiEvent.Message -> Snackbar.make(binding.root, event.text, Snackbar.LENGTH_LONG).show()
    is UiEvent.Ordered -> {
     root(OrdersFragment())
     // Lịch sử đơn thuộc mục Cá nhân: đánh dấu tab cho khớp mà không mở lại màn hình
     binding.bottomNav.menu.findItem(R.id.nav_profile).isChecked = true
     open(OrderDetailFragment().apply { arguments = Bundle().apply { putString("orderId", event.id) } })
     Snackbar.make(binding.root, "Đặt hàng thành công", Snackbar.LENGTH_LONG).show()
    }
   } } }
   launch { vm.cart.collect { lines ->
    val count = lines.sumOf { it.quantity }
    binding.bottomNav.getOrCreateBadge(R.id.nav_cart).apply { number = count; isVisible = count > 0 && vm.session.value != null }
   } }
  } }
 }
 fun open(fragment: Fragment) {
  supportFragmentManager.beginTransaction().replace(R.id.container, fragment).addToBackStack(null).commit()
 }
 private fun root(fragment: Fragment) {
  supportFragmentManager.popBackStackImmediate(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
  supportFragmentManager.beginTransaction().replace(R.id.container, fragment).commit()
 }
 private fun toolbar() {
  binding.toolbar.navigationIcon = if (supportFragmentManager.backStackEntryCount > 0) androidx.appcompat.content.res.AppCompatResources.getDrawable(this, R.drawable.ic_back) else null
  binding.toolbar.subtitle = if (vm.session.value?.demo == true) getString(R.string.toolbar_demo) else null
 }
}
