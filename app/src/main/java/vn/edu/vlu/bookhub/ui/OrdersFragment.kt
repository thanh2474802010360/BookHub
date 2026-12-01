package vn.edu.vlu.bookhub.ui
import kotlinx.coroutines.flow.collect
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.databinding.FragmentOrdersBinding
class OrdersFragment: BaseFragment(R.layout.fragment_orders) {
 private var binding: FragmentOrdersBinding? = null
 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentOrdersBinding.bind(view); binding = b
  val adapter = OrderAdapter { id -> open(OrderDetailFragment().apply { arguments = Bundle().apply { putString("orderId", id) } }) }
  b.list.layoutManager = LinearLayoutManager(requireContext()); b.list.adapter = adapter
  observe { vm.orders.collect { adapter.submitList(it); b.empty.isVisible = it.isEmpty() } }
 }
 override fun onDestroyView() { binding?.list?.adapter = null; binding = null; super.onDestroyView() }
}
