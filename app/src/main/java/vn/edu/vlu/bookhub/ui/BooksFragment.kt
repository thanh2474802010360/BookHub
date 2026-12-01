package vn.edu.vlu.bookhub.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.data.Rules
import vn.edu.vlu.bookhub.databinding.FragmentBooksBinding

class BooksFragment : BaseFragment(R.layout.fragment_books) {

 private var binding: FragmentBooksBinding? = null

 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentBooksBinding.bind(view)
  binding = b

  // Fragment này dùng chung cho tab "Sách" và tab "Yêu thích"
  val favoriteOnly = arguments?.getBoolean("favorites") == true

  // Danh sách sách
  val adapter = BookAdapter(::showBook)
  b.list.layoutManager = LinearLayoutManager(requireContext())
  b.list.adapter = adapter

  // Cuộn tới cuối danh sách thì tải thêm trang sau
  b.list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
   override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
    val reachedBottom = !rv.canScrollVertically(1)
    if (!favoriteOnly && dy > 0 && reachedBottom) {
     vm.loadMore()
    }
   }
  })

  // Tiêu đề và thông báo rỗng theo từng tab
  b.heading.setText(if (favoriteOnly) R.string.favorites_heading else R.string.books_heading)
  b.empty.setText(if (favoriteOnly) R.string.favorites_empty else R.string.books_empty)

  // Tab Yêu thích không cần nút làm mới và dòng trạng thái API
  b.refresh.isVisible = !favoriteOnly
  b.status.isVisible = !favoriteOnly

  // Ô tìm kiếm
  b.search.setText(vm.query.value)
  b.search.doAfterTextChanged { vm.query.value = it.toString() }

  // Bộ lọc thể loại
  b.category.adapter = ArrayAdapter(
   requireContext(),
   android.R.layout.simple_spinner_dropdown_item,
   vm.categories
  )
  b.category.setSelection(vm.categories.indexOf(vm.category.value).coerceAtLeast(0))
  b.category.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
   override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
    vm.category.value = vm.categories[position]
   }

   override fun onNothingSelected(parent: AdapterView<*>?) = Unit
  }

  // Nút làm mới
  b.refresh.setOnClickListener { vm.refresh() }

  // Kéo xuống để làm mới, chỉ bật ở tab Sách
  b.swipe.isEnabled = !favoriteOnly
  b.swipe.setOnRefreshListener { vm.refresh() }

  // Dùng applicationContext để kiểm tra ảnh bìa (không giữ tham chiếu tới Fragment)
  val ctx = requireContext().applicationContext

  observe {
   // Lọc danh sách theo yêu thích + thể loại + từ khoá
   launch {
    combine(vm.books, vm.favorites, vm.query, vm.category) { books, fav, query, category ->
     books.filter { book ->
      val inTab = if (favoriteOnly) book.id in fav else book.active
      val inCategory = category == "Tất cả" || category == book.category
      // Tìm theo đầu từ, bỏ dấu (xem Rules.matches)
      val matchQuery = Rules.matches(query, book.title + " " + book.author)
      inTab && inCategory && matchQuery
     }
      // Sách có ảnh bìa sẵn trong app lên trước, sách còn lại xếp sau.
      // Trong mỗi nhóm vẫn giữ thứ tự theo tên sách như cũ.
      .partition { hasLocalCover(ctx, it.id) }
      .let { (coBia, conLai) -> coBia + conLai }
    }.collect { list ->
     adapter.submitList(list)
     b.empty.isVisible = list.isEmpty()
    }
   }

   // Trạng thái đang tải
   launch {
    vm.loading.collect { isLoading ->
     b.progress.isVisible = isLoading
     b.refresh.isEnabled = !isLoading
     // Vòng xoay tự hiện khi người dùng kéo; ở đây chỉ tắt nó khi tải xong
     if (!isLoading) b.swipe.isRefreshing = false
    }
   }

   // Dòng trạng thái
   launch { vm.status.collect { b.status.text = it } }
  }
 }

 override fun onDestroyView() {
  binding?.list?.adapter = null
  binding = null
  super.onDestroyView()
 }
}