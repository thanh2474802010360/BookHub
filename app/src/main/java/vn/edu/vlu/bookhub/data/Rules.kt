package vn.edu.vlu.bookhub.data
import java.text.Normalizer
object Rules {
 fun normalize(s: String): String = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase().replace('đ', 'd')
 // Tìm kiếm theo đầu từ: "l" khớp "Little Women" nhưng không khớp "Dracula".
 // Bỏ dấu trước khi so nên gõ "tung" vẫn khớp "Tùng".
 fun matches(query: String, text: String): Boolean {
  val q = normalize(query.trim())
  if (q.isBlank()) return true
  return Regex("\\b" + Regex.escape(q)).containsMatchIn(normalize(text))
 }
 fun validPhone(s: String): Boolean = s.trim().replace(" ", "").matches(Regex("(0[0-9]{9}|\\+84[0-9]{9})"))
 fun validateRecipient(name: String, phone: String, address: String): String? = when {
  name.trim().length < 2 -> "Họ tên cần ít nhất 2 ký tự"
  !validPhone(phone) -> "Số điện thoại cần dạng 0xxxxxxxxx hoặc +84xxxxxxxxx"
  address.trim().length < 5 -> "Địa chỉ cần ít nhất 5 ký tự"
  else -> null
 }
 fun total(lines: List<Pair<Long, Int>>): Long = lines.sumOf { (price, qty) ->
  require(price >= 0 && qty in 1..10)
  Math.multiplyExact(price, qty.toLong())
 }
}
