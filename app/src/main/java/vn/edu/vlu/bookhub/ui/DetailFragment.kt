package vn.edu.vlu.bookhub.ui
import kotlinx.coroutines.flow.collect
import android.os.Bundle
import android.view.View
import com.bumptech.glide.Glide
import kotlinx.coroutines.flow.combine
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.databinding.FragmentDetailBinding
class DetailFragment: BaseFragment(R.layout.fragment_detail) {
 private var binding: FragmentDetailBinding? = null
 override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
  val b = FragmentDetailBinding.bind(view); binding = b
  val id = requireArguments().getInt("bookId")
  b.add.setOnClickListener { vm.add(id) }; b.favorite.setOnClickListener { vm.favorite(id) }
  observe { combine(vm.books, vm.favorites) { books, favorites -> books.firstOrNull { it.id == id } to (id in favorites) }.collect { (book, favorite) ->
   b.add.isEnabled = book != null; b.favorite.isEnabled = book != null
   if (book != null) {
    b.title.text = book.title; b.author.text = book.author; b.category.text = book.category
    b.price.text = money(book.priceVnd); b.description.text = book.description
    b.favorite.setText(if (favorite) R.string.detail_remove_favorite else R.string.detail_add_favorite)
    Glide.with(this@DetailFragment)
     .load(bookCover(requireContext(), book.id, book.imageUrl))
     .placeholder(R.drawable.cover_placeholder)
     .error(LetterCoverDrawable(book.title))     .into(b.cover)
   }
  } }
 }
 override fun onDestroyView() { binding = null; super.onDestroyView() }
}
