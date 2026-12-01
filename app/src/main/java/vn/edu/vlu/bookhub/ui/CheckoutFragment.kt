package vn.edu.vlu.bookhub.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.data.Rules
import vn.edu.vlu.bookhub.databinding.FragmentCheckoutBinding

class CheckoutFragment : BaseFragment(R.layout.fragment_checkout) {

 private var binding: FragmentCheckoutBinding? = null

 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentCheckoutBinding.bind(view)
  binding = b

  // Xóa thông báo lỗi khi người dùng sửa nội dung
  b.recipient.doAfterTextChanged {
   b.recipientLayout.error = null
  }

  b.phone.doAfterTextChanged {
   b.phoneLayout.error = null
  }

  b.address.doAfterTextChanged {
   b.addressLayout.error = null
  }

  b.confirm.setOnClickListener {
   if (vm.checkoutBusy.value) {
    return@setOnClickListener
   }

   val name = b.recipient.text.toString().trim()
   val phone = b.phone.text.toString().trim()
   val address = b.address.text.toString().trim()

   b.recipientLayout.error =
    if (name.length < 2) {
     "Họ tên cần ít nhất 2 ký tự"
    } else {
     null
    }

   b.phoneLayout.error =
    if (!Rules.validPhone(phone)) {
     "Nhập dạng 0xxxxxxxxx hoặc +84xxxxxxxxx"
    } else {
     null
    }

   b.addressLayout.error =
    if (address.length < 5) {
     "Địa chỉ cần ít nhất 5 ký tự"
    } else {
     null
    }

   // Đưa con trỏ đến ô sai đầu tiên
   when {
    b.recipientLayout.error != null -> {
     b.recipient.requestFocus()
    }

    b.phoneLayout.error != null -> {
     b.phone.requestFocus()
    }

    b.addressLayout.error != null -> {
     b.address.requestFocus()
    }

    vm.cart.value.isEmpty() -> {
     vm.message("Giỏ hàng đang trống.")
    }

    else -> {
     vm.checkout(name, phone, address)
    }
   }
  }

  observe {
   launch {
    vm.cart.collect { lines ->
     val items = lines.joinToString("\n\n") { line ->
      getString(
       R.string.checkout_item,
       line.book.title,
       line.quantity,
       money(line.book.priceVnd * line.quantity)
      )
     }

     val total = Rules.total(
      lines.map { it.book.priceVnd to it.quantity }
     )

     b.summary.text =
      if (lines.isEmpty()) {
       "Giỏ hàng đang trống."
      } else {
       getString(
        R.string.checkout_summary,
        items,
        money(total)
       )
      }
    }
   }

   launch {
    combine(
     vm.checkoutBusy,
     vm.cart
    ) { busy, lines ->
     busy to lines.isNotEmpty()
    }.collect { (busy, hasItems) ->
     b.confirm.isEnabled = !busy && hasItems

     b.progress.isVisible = busy
     b.status.isVisible = busy

     b.status.text =
      if (busy) {
       getString(R.string.checkout_checking)
      } else {
       ""
      }

     b.confirm.text =
      if (busy) {
       getString(R.string.checkout_processing)
      } else {
       getString(R.string.checkout_confirm)
      }

     b.recipient.isEnabled = !busy
     b.phone.isEnabled = !busy
     b.address.isEnabled = !busy
    }
   }
  }
 }

 override fun onDestroyView() {
  binding = null
  super.onDestroyView()
 }
}