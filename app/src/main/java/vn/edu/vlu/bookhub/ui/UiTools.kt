package vn.edu.vlu.bookhub.ui
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import vn.edu.vlu.bookhub.R
fun money(value: Long): String = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value) + " đ"
fun date(value: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("vi", "VN")).format(Date(value))
abstract class BaseFragment(layout: Int): Fragment(layout) {
 protected val vm: MainViewModel by activityViewModels()
 protected fun observe(block: suspend CoroutineScope.() -> Unit) { viewLifecycleOwner.lifecycleScope.launch { viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED, block) } }
 protected fun open(fragment: Fragment) { (requireActivity() as MainActivity).open(fragment) }
 protected fun showBook(id: Int) { open(DetailFragment().apply { arguments = Bundle().apply { putInt("bookId", id) } }) }
}
