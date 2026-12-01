package vn.edu.vlu.bookhub.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.net.Uri
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders

// Gutenberg hay chặn (lỗi 503) các yêu cầu không có User-Agent giống trình duyệt
private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) BookHub/1.0"

// Tên file ảnh bìa trong res/drawable của một cuốn sách
private fun coverName(bookId: Int): String = if (bookId == 1342) "bia_pride" else "bia_$bookId"

/** Sách có ảnh bìa sẵn trong res/drawable hay không (dùng để đưa lên đầu danh sách). */
@SuppressLint("DiscouragedApi") // tra ảnh theo tên file để thêm ảnh không phải sửa code
fun hasLocalCover(context: Context, bookId: Int): Boolean =
    context.resources.getIdentifier(coverName(bookId), "drawable", context.packageName) != 0

/**
 * Chọn nguồn ảnh bìa cho một cuốn sách:
 * 1. Ưu tiên ảnh có sẵn trong app: res/drawable/bia_<id>.jpg (ví dụ bia_84.jpg cho Frankenstein).
 * 2. Nếu chưa có ảnh trong app thì Glide tải ảnh từ URL online (yêu cầu Glide tải ảnh URL của đề bài).
 * Muốn thêm ảnh mới: chỉ cần chép file đặt đúng tên vào res/drawable, không cần sửa code.
 */
fun bookCover(context: Context, bookId: Int, imageUrl: String): Any {
    if (hasLocalCover(context, bookId)) {
        // Trả về Uri theo TÊN file thay vì số ID.
        // Số ID tài nguyên thay đổi mỗi khi thêm ảnh mới nên Glide lấy nhầm ảnh trong cache;
        // còn tên file thì cố định nên cache luôn khớp đúng ảnh.
        return Uri.parse("android.resource://${context.packageName}/drawable/${coverName(bookId)}")
    }
    return GlideUrl(
        imageUrl,
        LazyHeaders.Builder()
            .addHeader("User-Agent", USER_AGENT)
            .build()
    )
}

/**
 * Ảnh bìa dự phòng: khi không tải được ảnh (mất mạng, máy chủ lỗi),
 * vẽ nền màu + chữ cái đầu của tên sách. Cùng một cuốn luôn ra cùng một màu.
 */
class LetterCoverDrawable(title: String) : Drawable() {

    private val palette = intArrayOf(
        0xFF1B5E57.toInt(), // xanh lục đậm (màu chủ đạo của app)
        0xFF8D4E2A.toInt(), // nâu cam
        0xFF3F51B5.toInt(), // xanh dương
        0xFF6D4C41.toInt(), // nâu
        0xFF2E7D32.toInt(), // xanh lá
        0xFF7B1FA2.toInt()  // tím
    )

    // Bỏ mạo từ tiếng Anh ở đầu tên (A, An, The) để chữ cái đại diện có ý nghĩa hơn
    private val letter = title.trim()
        .replace(Regex("^(the|an|a)\\s+", RegexOption.IGNORE_CASE), "")
        .firstOrNull()?.uppercase() ?: "?"
    private val background = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette[Math.floorMod(title.hashCode(), palette.size)]
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun draw(canvas: Canvas) {
        val area = bounds
        canvas.drawRect(area, background)
        textPaint.textSize = area.height() * 0.4f
        // Căn chữ vào chính giữa theo chiều dọc
        val y = area.exactCenterY() - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(letter, area.exactCenterX(), y, textPaint)
    }

    override fun setAlpha(alpha: Int) {
        background.alpha = alpha
        textPaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        background.colorFilter = colorFilter
        textPaint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}