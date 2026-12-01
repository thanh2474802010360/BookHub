package vn.edu.vlu.bookhub
import org.junit.Assert.*
import org.junit.Test
import vn.edu.vlu.bookhub.data.Rules
import vn.edu.vlu.bookhub.data.remote.demoPrice
class RulesTest {
 @Test fun vietnameseSearchIgnoresAccents() { assertEquals("dang tim sach", Rules.normalize("Đặng Tìm Sách")) }
 @Test fun phoneAcceptsLocalAndCountryCode() { assertTrue(Rules.validPhone("0901234567")); assertTrue(Rules.validPhone("+84901234567")); assertFalse(Rules.validPhone("123")); assertFalse(Rules.validPhone("09012345678")) }
 @Test fun incompleteRecipientIsRejected() { assertNotNull(Rules.validateRecipient("", "0901234567", "123 ABC")); assertNotNull(Rules.validateRecipient("Tùng", "123", "123 ABC")); assertNotNull(Rules.validateRecipient("Tùng", "0901234567", "")) }
 @Test fun validRecipientAccepted() { assertNull(Rules.validateRecipient("Phan Thanh Tùng", "0901234567", "69 Đặng Thùy Trâm")) }
 @Test fun totalsAreIntegerVnd() { assertEquals(347000L, Rules.total(listOf(99000L to 3, 50000L to 1))); assertEquals(0L, Rules.total(emptyList())) }
 @Test(expected = IllegalArgumentException::class) fun quantityElevenRejected() { Rules.total(listOf(1000L to 11)) }
 @Test(expected = IllegalArgumentException::class) fun quantityZeroRejected() { Rules.total(listOf(1000L to 0)) }
 @Test(expected = IllegalArgumentException::class) fun negativePriceRejected() { Rules.total(listOf(-1L to 1)) }
 @Test fun demoPricesAreStable() { assertEquals(49000L + 10L * 10000, demoPrice(1342)) }
 @Test
 fun searchMatchesStartOfWord() {
  assertTrue(Rules.matches("war", "War and Peace Tolstoy, Leo"))
  assertTrue(Rules.matches("leo", "War and Peace Tolstoy, Leo"))
  assertTrue(Rules.matches("dick", "A Christmas Carol Dickens, Charles"))
  assertTrue(Rules.matches("tung", "Phan Thanh Tùng"))          // bỏ dấu
  assertTrue(Rules.matches("", "Dracula Stoker, Bram"))          // ô trống = hiện tất cả
  assertFalse(Rules.matches("l", "Dracula Stoker, Bram"))        // "l" giữa từ không tính
  assertFalse(Rules.matches("cula", "Dracula Stoker, Bram"))
 }
}
