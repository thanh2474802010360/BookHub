package vn.edu.vlu.bookhub.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collect
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.data.Rules
import vn.edu.vlu.bookhub.databinding.FragmentCartBinding

class CartFragment : BaseFragment(R.layout.fragment_cart) {

 private var binding: FragmentCartBinding? = null

 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentCartBinding.bind(view)
  binding = b

  b.list.layoutManager = LinearLayoutManager(requireContext())

  val adapter = CartAdapter(
   change = { id, delta ->
    vm.change(id, delta)
   },
   remove = { id ->
    val title = vm.cart.value
     .firstOrNull { it.book.id == id }
     ?.book
     ?.title
     ?: "Sách đã chọn"

    MaterialAlertDialogBuilder(requireContext())
     .setTitle("Xóa sách khỏi giỏ?")
     .setMessage("Bạn có muốn xóa \"$title\" khỏi giỏ hàng?")
     .setNegativeButton("Giữ lại", null)
     .setPositiveButton("Xóa") { _, _ ->
      vm.remove(id)
     }
     .show()
   }
  )

  b.list.adapter = adapter

  b.checkout.setOnClickListener {
   if (vm.cart.value.isEmpty()) {
    vm.message("Hãy thêm sách vào giỏ trước khi đặt hàng.")
   } else if (!vm.checkoutBusy.value) {
    open(CheckoutFragment())
   }
  }

  observe {
   vm.cart.collect { lines ->
    adapter.submitList(lines)

    b.empty.isVisible = lines.isEmpty()
    b.checkout.isEnabled = lines.isNotEmpty()

    val total = Rules.total(
     lines.map { it.book.priceVnd to it.quantity }
    )

    b.total.text = getString(
     R.string.total_amount,
     money(total)
    )
   }
  }
 }

 override fun onDestroyView() {
  binding?.list?.adapter = null
  binding = null
  super.onDestroyView()
 }
}