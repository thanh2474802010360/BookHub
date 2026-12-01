package vn.edu.vlu.bookhub.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import kotlinx.coroutines.flow.collect
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.databinding.FragmentAuthBinding

class AuthFragment : BaseFragment(R.layout.fragment_auth) {

 private var binding: FragmentAuthBinding? = null

 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentAuthBinding.bind(view)
  binding = b

  // Khôi phục email đã ghi nhớ
  if (savedInstanceState == null) {
   b.email.setText(vm.auth.rememberedEmail)
  }

  b.remember.isChecked = vm.auth.rememberedEmail.isNotEmpty()
  b.remember.isEnabled = vm.auth.encryptionAvailable

  // Chỉ hiện thông báo khi đăng nhập chưa khả dụng
  b.authStatus.isVisible = !vm.auth.configured
  b.authStatus.text =
   if (!vm.auth.configured) {
    "Đăng nhập hiện chưa khả dụng. Bạn có thể dùng thử ứng dụng."
   } else {
    ""
   }

  b.login.setOnClickListener {
   vm.signIn(
    email = b.email.text.toString(),
    password = b.password.text.toString(),
    register = false,
    remember = b.remember.isChecked
   )
  }

  b.register.setOnClickListener {
   vm.signIn(
    email = b.email.text.toString(),
    password = b.password.text.toString(),
    register = true,
    remember = b.remember.isChecked
   )
  }

  b.reset.setOnClickListener {
   vm.reset(b.email.text.toString())
  }

  b.demo.setOnClickListener {
   if (!vm.authBusy.value) {
    vm.auth.demo()
   }
  }

  observe {
   vm.authBusy.collect { busy ->
    b.progress.isVisible = busy

    b.login.isEnabled = !busy && vm.auth.configured
    b.register.isEnabled = !busy && vm.auth.configured
    b.reset.isEnabled = !busy && vm.auth.configured

    b.demo.isEnabled = !busy
    b.email.isEnabled = !busy
    b.password.isEnabled = !busy

    b.remember.isEnabled =
     !busy && vm.auth.encryptionAvailable
   }
  }
 }

 override fun onDestroyView() {
  binding = null
  super.onDestroyView()
 }
}