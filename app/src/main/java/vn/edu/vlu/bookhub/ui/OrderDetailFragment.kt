package vn.edu.vlu.bookhub.ui
import kotlinx.coroutines.flow.collect
import android.os.Bundle
import android.view.View
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.databinding.FragmentOrderDetailBinding
class OrderDetailFragment: BaseFragment(R.layout.fragment_order_detail) {
 private var binding: FragmentOrderDetailBinding? = null
 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentOrderDetailBinding.bind(view); binding = b
  observe {
   val data = vm.order(requireArguments().getString("orderId").orEmpty())
   if (data == null) { b.info.text = getString(R.string.order_not_found) }
   else {
    val (order, items) = data
    b.info.text = getString(R.string.order_info, order.orderId, date(order.createdAt), order.recipientName, order.phone, order.address)
    b.items.text = items.joinToString("\n\n") { getString(R.string.order_item_info, it.titleSnapshot, it.quantity, money(it.unitPriceVnd), money(it.quantity * it.unitPriceVnd)) }
    b.total.text = getString(R.string.total_amount, money(order.totalVnd))
   }
  }
 }
 override fun onDestroyView() { binding = null; super.onDestroyView() }
}
