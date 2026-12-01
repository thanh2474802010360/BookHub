package vn.edu.vlu.bookhub.ui

import android.os.Bundle
import android.view.View
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.databinding.FragmentProfileBinding

class ProfileFragment : BaseFragment(R.layout.fragment_profile) {

 private var binding: FragmentProfileBinding? = null

 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentProfileBinding.bind(view)
  binding = b

  // Thông tin tài khoản
  b.email.text = vm.session.value?.email
  b.mode.setText(
   if (vm.session.value?.demo == true) R.string.profile_mode_demo
   else R.string.profile_mode_firebase
  )

  // Nút xem lịch sử đơn
  b.orders.setOnClickListener { open(OrdersFragment()) }

  // Nút đăng xuất có hộp thoại xác nhận
  b.logout.setOnClickListener {
   MaterialAlertDialogBuilder(requireContext())
    .setTitle("Đăng xuất?")
    .setMessage("Giỏ hàng và đơn vẫn lưu trên thiết bị theo tài khoản.")
    .setNegativeButton("Ở lại", null)
    .setPositiveButton("Đăng xuất") { _, _ -> vm.logout() }
    .show()
  }

  // MỚI: Thống kê cá nhân, tự cập nhật khi dữ liệu Room thay đổi
  observe {
   combine(vm.favorites, vm.orders) { favorites, orders ->
    Triple(favorites.size, orders.size, orders.sumOf { it.totalVnd })
   }.collect { (favoriteCount, orderCount, totalSpent) ->
    b.stats.text = getString(
     R.string.profile_stats,
     favoriteCount,
     orderCount,
     money(totalSpent)
    )
   }
  }
 }

 override fun onDestroyView() {
  binding = null
  super.onDestroyView()
 }
}