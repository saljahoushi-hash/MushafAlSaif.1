package com.alsaif.mushaf.ui.theme

import com.alsaif.mushaf.tr
import com.alsaif.mushaf.num

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.alsaif.mushaf.R
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface

// ===== الهوية: فاتح + أخضر (بدون أسود ولا ذهبي) =====
val Black = Color(0xFFF4F7F5)        // خلفية الشاشات (فاتحة)
val Surface = Color(0xFFFFFFFF)      // البطاقات
val Surface2 = Color(0xFFE9F3ED)     // عناصر مرفوعة
val Gold = Color(0xFF1E8A5A)         // اللون المميّز: أخضر
val GoldLight = Color(0xFF0E4A3A)    // العناوين: أخضر داكن
val GoldDeep = Color(0xFF146B45)     // أخضر أعمق
val Ink = Color(0xFF1B1F1D)          // النص الأساسي
val Muted = Color(0xFF6B7A72)        // نص ثانوي
val Line = Color(0xFFD9E4DE)         // الفواصل
val PageBg = Color(0xFFF2F7EC)       // صفحة المصحف
val OnAccent = Color(0xFFFFFFFF)     // نص فوق الأخضر
val HeaderGreen = Color(0xFF0E5A40)  // ترويسة خضراء داكنة

val GoldGradient = Brush.linearGradient(listOf(Color(0xFF27A06A), Gold, GoldDeep))
val GoldBorder = Brush.linearGradient(listOf(Gold.copy(alpha = 0.9f), GoldDeep.copy(alpha = 0.5f), Gold.copy(alpha = 0.9f)))
val HeaderGradient = Brush.linearGradient(listOf(Color(0xFF0B4F3A), Color(0xFF1E8A5A)))

/**
 * الخطوط: ضع الملفات داخل app/src/main/assets/fonts/ (من Google Fonts):
 *  - AmiriQuran-Regular.ttf  لنص المصحف
 *  - ArefRuqaa-Bold.ttf      لاسم التطبيق
 * إذا لم توجد، يستخدم التطبيق خط النظام تلقائياً.
 */
object AppFonts {
    var quran: FontFamily = FontFamily.Serif
        private set
    var logo: FontFamily = FontFamily.Serif
        private set

    fun init(context: Context) {
        quran = load(context, "fonts/AmiriQuran-Regular.ttf") ?: FontFamily.Serif
        logo = load(context, "fonts/ArefRuqaa-Bold.ttf") ?: FontFamily.Serif
    }

    private fun load(context: Context, path: String): FontFamily? = try {
        FontFamily(Typeface(android.graphics.Typeface.createFromAsset(context.assets, path)))
    } catch (e: Exception) {
        null
    }
}

@Composable
fun MushafTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Gold,
            onPrimary = OnAccent,
            secondary = GoldLight,
            onSecondary = OnAccent,
            background = Black,
            onBackground = Ink,
            surface = Surface,
            onSurface = Ink,
            surfaceVariant = Surface2,
            onSurfaceVariant = Muted,
            outline = Line,
        ),
        content = content,
    )
}

/** شعار التطبيق: محراب بزخارف إسلامية ومصحف مفتوح على رحل وهلال */
@Composable
fun MushafLogo(
    modifier: Modifier,
    @Suppress("UNUSED_PARAMETER") background: Color = Black,
    @Suppress("UNUSED_PARAMETER") accent: Color = Gold,
    @Suppress("UNUSED_PARAMETER") blade: Color = GoldLight,
    @Suppress("UNUSED_PARAMETER") drawBackground: Boolean = true,
) {
    Image(
        painter = painterResource(R.drawable.app_logo),
        contentDescription = "شعار القرآن الكريم",
        modifier = modifier,
    )
}

/** شارة النجمة الثمانية لأرقام السور */
@Composable
fun StarBadge(modifier: Modifier, color: Color = Gold) {
    Canvas(modifier) {
        val side = size.minDimension * 0.6f
        val tl = Offset((size.width - side) / 2, (size.height - side) / 2)
        drawRect(color, topLeft = tl, size = Size(side, side), style = Stroke(1.5f * density))
        rotate(45f) { drawRect(color, topLeft = tl, size = Size(side, side), style = Stroke(1.5f * density)) }
    }
}

/** زخرفة فاصلة ذهبية: خط رفيع بمعيّن في الوسط */
@Composable
fun GoldDivider(modifier: Modifier) {
    Canvas(modifier) {
        val cy = size.height / 2
        val cx = size.width / 2
        val d = 4f * density
        drawLine(
            Brush.horizontalGradient(listOf(Color.Transparent, Gold, Color.Transparent)),
            Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1f * density,
        )
        val diamond = Path().apply {
            moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close()
        }
        drawPath(diamond, Gold)
    }
}

// ===== ثيمات صفحة المصحف (يختارها المستخدم من الإعدادات) =====
data class ReaderTheme(
    val name: String,
    val page: Color,      // خلفية الصفحة
    val text: Color,      // لون نص الآيات
    val accent: Color,    // أرقام الآيات والإطار
    val header: Color,    // خلفية ترويسة السورة
    val headerText: Color,
    val screen: Color,    // خلفية الشاشة حول الصفحة
    val highlight: Color = accent.copy(alpha = 0.25f), // تظليل الآية المتلوّة
    val lines: Color = Color.Transparent,              // خطوط بين الأسطر
    val bar: Color = header,                           // شريط اسم السورة والجزء
)

val READER_THEMES = listOf(
    ReaderTheme(
        tr("أخضر المصحف", "সবুজ"),
        page = Color(0xFFF2F7EC), text = Color(0xFF111111), accent = Color(0xFF111111),
        header = Color(0xFFCFE6C6), headerText = Color(0xFF0E4A3A), screen = Color(0xFFF2F7EC),
        highlight = Color(0xFFDCEBD2), lines = Color(0xFFD3DCD0), bar = Color(0xFF9CC79F),
    ),
    ReaderTheme(tr("ذهبي ليلي", "সোনালি রাত"), Color(0xFF100F0D), Color(0xFFF4EBD6), Color(0xFFD4AF37), Color(0xFF0A0A0A), Color(0xFFF1D57E), Color(0xFF0A0A0A)),
    ReaderTheme(tr("ورقي كلاسيكي", "ক্লাসিক কাগজ"), Color(0xFFFBF5E6), Color(0xFF1F1A12), Color(0xFFA8862A), Color(0xFF1F1A12), Color(0xFFF1D57E), Color(0xFF0A0A0A)),
    ReaderTheme(tr("أبيض نقي", "সাদা"), Color(0xFFFFFFFF), Color(0xFF111111), Color(0xFFB8932F), Color(0xFF111111), Color(0xFFF1D57E), Color(0xFF0A0A0A)),
    ReaderTheme(tr("سيبيا دافئ", "উষ্ণ সেপিয়া"), Color(0xFFF1E0BE), Color(0xFF3A2814), Color(0xFF8A5A1E), Color(0xFF3A2814), Color(0xFFF1E0BE), Color(0xFF1A130A)),
    ReaderTheme(tr("زمردي", "পান্না সবুজ"), Color(0xFF0E2A20), Color(0xFFF2EBD8), Color(0xFFD4AF37), Color(0xFF071A13), Color(0xFFF1D57E), Color(0xFF061510)),
    ReaderTheme(tr("كحلي ملكي", "রাজকীয় নীল"), Color(0xFF0D1626), Color(0xFFE9EEF7), Color(0xFFD4AF37), Color(0xFF070D18), Color(0xFFF1D57E), Color(0xFF070D18)),
    ReaderTheme(tr("عنابي", "মেরুন"), Color(0xFF2A0F14), Color(0xFFF5E8E2), Color(0xFFD4AF37), Color(0xFF1A080B), Color(0xFFF1D57E), Color(0xFF14060A)),
    ReaderTheme(tr("أسود خالص", "কালো"), Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFFD4AF37), Color(0xFF000000), Color(0xFFF1D57E), Color(0xFF000000)),
)

// ===== ألوان أحكام التجويد =====
data class TajweedRule(val codes: String, val name: String, val light: Color, val dark: Color)

val TAJWEED_RULES = listOf(
    TajweedRule("g", tr("غنّة", "গুন্নাহ"), Color(0xFFE8700F), Color(0xFFFFA24D)),
    TajweedRule("a", tr("إدغام بغنّة", "ইদগাম বি-গুন্নাহ"), Color(0xFF169777), Color(0xFF3FD1A8)),
    TajweedRule("u", tr("إدغام بلا غنّة", "ইদগাম বিলা গুন্নাহ"), Color(0xFF1E8A00), Color(0xFF6BD65A)),
    TajweedRule("f", tr("إخفاء", "ইখফা"), Color(0xFF9400A8), Color(0xFFD46BFF)),
    TajweedRule("c", tr("إخفاء شفوي", "ইখফা শাফাভি"), Color(0xFFC2009F), Color(0xFFFF6BE8)),
    TajweedRule("w", tr("إدغام شفوي", "ইদগাম শাফাভি"), Color(0xFF4F9E00), Color(0xFF9BE05A)),
    TajweedRule("i", tr("إقلاب", "ইক্বলাব"), Color(0xFF0A9AD6), Color(0xFF5CD3FF)),
    TajweedRule("q", tr("قلقلة", "ক্বলক্বলাহ"), Color(0xFFD10010), Color(0xFFFF5A5F)),
    TajweedRule("np", tr("مدّ طبيعي / جائز", "মাদ্দ তাবয়ি / জায়েজ"), Color(0xFF3F6BEA), Color(0xFF86A6FF)),
    TajweedRule("mo", tr("مدّ لازم / واجب", "মাদ্দ লাজিম / ওয়াজিব"), Color(0xFF0B1BA8), Color(0xFF6F84FF)),
    TajweedRule("hsldb", tr("لا يُنطق / همزة وصل", "উচ্চারিত হয় না / হামযাতুল ওয়াসল"), Color(0xFF9A9A9A), Color(0xFF7D7A73)),
)

fun tajweedColor(code: Char, darkPage: Boolean): Color? =
    TAJWEED_RULES.firstOrNull { code in it.codes }?.let { if (darkPage) it.dark else it.light }

val ReaderTheme.isDark: Boolean get() = (page.red * 0.299f + page.green * 0.587f + page.blue * 0.114f) < 0.5f
