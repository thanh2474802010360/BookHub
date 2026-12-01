package vn.edu.vlu.bookhub.ui
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import vn.edu.vlu.bookhub.R
import vn.edu.vlu.bookhub.data.local.*
import vn.edu.vlu.bookhub.databinding.*
class BookAdapter(private val click: (Int) -> Unit): ListAdapter<BookEntity, BookAdapter.Holder>(object: DiffUtil.ItemCallback<BookEntity>() {
 override fun areItemsTheSame(a: BookEntity, b: BookEntity) = a.id == b.id
 override fun areContentsTheSame(a: BookEntity, b: BookEntity) = a == b
}) {
 class Holder(val b: ItemBookBinding): RecyclerView.ViewHolder(b.root)
 override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false))
 override fun onBindViewHolder(holder: Holder, position: Int) {
  val item = getItem(position); val b = holder.b
  b.title.text = item.title; b.author.text = item.author; b.price.text = money(item.priceVnd)
  Glide.with(b.cover)
   .load(bookCover(b.root.context, item.id, item.imageUrl))
   .placeholder(R.drawable.cover_placeholder)
   .error(LetterCoverDrawable(item.title))   .into(b.cover)
  b.root.setOnClickListener { click(item.id) }
 }
 override fun onViewRecycled(holder: Holder) { Glide.with(holder.b.cover).clear(holder.b.cover); super.onViewRecycled(holder) }
}
class CartAdapter(private val change: (Int, Int) -> Unit, private val remove: (Int) -> Unit): ListAdapter<CartLine, CartAdapter.Holder>(object: DiffUtil.ItemCallback<CartLine>() {
 override fun areItemsTheSame(a: CartLine, b: CartLine) = a.book.id == b.book.id
 override fun areContentsTheSame(a: CartLine, b: CartLine) = a == b
}) {
 class Holder(val b: ItemCartBinding): RecyclerView.ViewHolder(b.root)
 override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false))
 override fun onBindViewHolder(holder: Holder, position: Int) {
  val item = getItem(position); val b = holder.b
  Glide.with(b.cover)
   .load(bookCover(b.root.context, item.book.id, item.book.imageUrl))
   .placeholder(R.drawable.cover_placeholder)
   .error(LetterCoverDrawable(item.book.title))
   .into(b.cover)
  b.title.text = item.book.title; b.price.text = b.root.context.getString(R.string.cart_line_price, money(item.book.priceVnd), money(item.book.priceVnd * item.quantity))
  b.quantity.text = b.root.context.getString(R.string.quantity_value, item.quantity); b.minus.isEnabled = item.quantity > 1; b.plus.isEnabled = item.quantity < 10
  b.minus.setOnClickListener { change(item.book.id, -1) }; b.plus.setOnClickListener { change(item.book.id, 1) }; b.remove.setOnClickListener { remove(item.book.id) }
 }
 override fun onViewRecycled(holder: Holder) { Glide.with(holder.b.cover).clear(holder.b.cover); super.onViewRecycled(holder) }
}
class OrderAdapter(private val click: (String) -> Unit): ListAdapter<OrderEntity, OrderAdapter.Holder>(object: DiffUtil.ItemCallback<OrderEntity>() {
 override fun areItemsTheSame(a: OrderEntity, b: OrderEntity) = a.orderId == b.orderId
 override fun areContentsTheSame(a: OrderEntity, b: OrderEntity) = a == b
}) {
 class Holder(val b: ItemOrderBinding): RecyclerView.ViewHolder(b.root)
 override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
 override fun onBindViewHolder(holder: Holder, position: Int) {
  val item = getItem(position); holder.b.title.text = holder.b.root.context.getString(R.string.order_short_id, item.orderId.take(8).uppercase()); holder.b.date.text = date(item.createdAt)
  holder.b.total.text = money(item.totalVnd); holder.b.root.setOnClickListener { click(item.orderId) }
 }
}
