package com.shawal.app

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale

class Pal(
    val ground: Int, val surface: Int, val ink: Int, val accent: Int, val special: Int,
    val onAccent: Int, val muted: Int, val border: Int, val trackBg: Int,
    val good: Int, val bad: Int, val bar: Int, val onBar: Int, val dark: Boolean
)

object Theme {
    private const val PREF = "shawal"
    private const val KEY = "mode"

    val LIGHT = Pal(
        ground = 0xFFF4F1E9.toInt(), surface = 0xFFFFFFFF.toInt(), ink = 0xFF1B1917.toInt(),
        accent = 0xFF26241F.toInt(), special = 0xFFA9552F.toInt(), onAccent = 0xFFF7F2E8.toInt(),
        muted = 0xFF77716A.toInt(), border = 0xFFDFD9CC.toInt(), trackBg = 0xFFE8E3D7.toInt(),
        good = 0xFF2F6B4C.toInt(), bad = 0xFFA8432F.toInt(),
        bar = 0xFF26241F.toInt(), onBar = 0xFFF7F2E8.toInt(), dark = false
    )

    val DARK = Pal(
        ground = 0xFF0F1A16.toInt(), surface = 0xFF16241E.toInt(), ink = 0xFFEDE7D7.toInt(),
        accent = 0xFF5CB89B.toInt(), special = 0xFFE3B455.toInt(), onAccent = 0xFF0F1A16.toInt(),
        muted = 0xFF8FA79C.toInt(), border = 0xFF25362E.toInt(), trackBg = 0xFF1E2E27.toInt(),
        good = 0xFF6FC79A.toInt(), bad = 0xFFE08573.toInt(),
        bar = 0xFF16241E.toInt(), onBar = 0xFFEDE7D7.toInt(), dark = true
    )

    fun mode(c: Context): Int = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getInt(KEY, 0)

    fun setMode(c: Context, m: Int) {
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putInt(KEY, m).apply()
    }

    fun isDark(c: Context): Boolean = when (mode(c)) {
        1 -> false
        2 -> true
        else -> (c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
    }

    fun of(c: Context): Pal = if (isDark(c)) DARK else LIGHT

    fun apply(a: Activity) {
        a.setTheme(if (isDark(a)) R.style.AppTheme_Dark else R.style.AppTheme)
    }
}

fun dp(c: Context, v: Float): Int = Math.round(v * c.resources.displayMetrics.density)

fun mix(a: Int, b: Int, t: Float): Int {
    val ar = Color.red(a); val ag = Color.green(a); val ab = Color.blue(a)
    val br = Color.red(b); val bg = Color.green(b); val bb = Color.blue(b)
    return Color.argb(
        255,
        Math.round(ar + (br - ar) * t),
        Math.round(ag + (bg - ag) * t),
        Math.round(ab + (bb - ab) * t)
    )
}

fun withAlpha(c: Int, a: Int): Int = Color.argb(a, Color.red(c), Color.green(c), Color.blue(c))

private val df = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
private val df0 = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))

fun money(cents: Long): String = df.format(cents / 100.0)
fun moneyShort(cents: Long): String = df0.format(Math.round(cents / 100.0))
fun pct(part: Long, whole: Long): Int = if (whole <= 0) 0 else Math.round(part * 100.0 / whole).toInt()

val MONTHS = arrayOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

fun monthStart(y: Int, m: Int): Long {
    val c = Calendar.getInstance()
    c.set(y, m, 1, 0, 0, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

fun monthEnd(y: Int, m: Int): Long {
    val c = Calendar.getInstance()
    c.set(y, m, 1, 0, 0, 0)
    c.add(Calendar.MONTH, 1)
    return c.timeInMillis
}

fun nowMonthKey(): String {
    val c = Calendar.getInstance()
    return String.format(Locale.US, "%04d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1)
}

fun monthTitle(): String {
    val c = Calendar.getInstance()
    return MONTHS[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR)
}
