package com.shawal.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

const val MAXW = 560f

fun shape(c: Context, color: Int, radiusDp: Float, strokeColor: Int = 0, strokeDp: Float = 0f): GradientDrawable {
    val g = GradientDrawable()
    g.setColor(color)
    g.cornerRadius = dp(c, radiusDp).toFloat()
    if (strokeColor != 0) g.setStroke(dp(c, strokeDp), strokeColor)
    return g
}

fun text(c: Context, s: String, sizeSp: Float, color: Int, bold: Boolean = false): TextView {
    val t = TextView(c)
    t.text = s
    t.setTextSize(sizeSp)
    t.setTextColor(color)
    t.typeface = if (bold) Typeface.create("sans-serif-medium", Typeface.NORMAL) else Typeface.DEFAULT
    t.fontFeatureSettings = "tnum"
    t.includeFontPadding = false
    return t
}

fun num(c: Context, s: String, sizeSp: Float, color: Int, bold: Boolean = true): TextView {
    val t = text(c, s, sizeSp, color, false)
    t.typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.create("sans-serif-light", Typeface.NORMAL)
    return t
}

fun lp(w: Int, h: Int, weight: Float = 0f): LinearLayout.LayoutParams {
    val p = LinearLayout.LayoutParams(w, h)
    p.weight = weight
    return p
}

fun vrow(c: Context): LinearLayout {
    val l = LinearLayout(c)
    l.orientation = LinearLayout.HORIZONTAL
    l.gravity = Gravity.CENTER_VERTICAL
    return l
}

fun vcol(c: Context): LinearLayout {
    val l = LinearLayout(c)
    l.orientation = LinearLayout.VERTICAL
    return l
}

fun card(c: Context, p: Pal, radiusDp: Float = 20f): LinearLayout {
    val l = vcol(c)
    l.background = shape(c, p.surface, radiusDp, p.border, 1f)
    return l
}

fun heroCard(c: Context, p: Pal, radiusDp: Float = 20f): LinearLayout {
    val l = vcol(c)
    l.background = shape(c, p.accent, radiusDp)
    l.elevation = dp(c, 6f).toFloat()
    return l
}

fun tap(v: View, ripple: Int) {
    v.isClickable = true
    val bg = v.background
    if (bg != null) v.background = RippleDrawable(ColorStateList.valueOf(withAlpha(ripple, 0x40)), bg, null)
}

fun moneyPair(c: Context, cents: Long, sizeSp: Float, color: Int, suffixColor: Int, suffixSp: Float = 0f): LinearLayout {
    val r = vrow(c)
    r.addView(num(c, money(cents), sizeSp, color))
    val s = text(c, "ج.م", if (suffixSp > 0f) suffixSp else sizeSp * 0.45f, suffixColor, true)
    val slp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    slp.marginStart = dp(c, 6f)
    r.addView(s, slp)
    return r
}

fun gap(c: Context, hDp: Float): View {
    val v = View(c)
    v.layoutParams = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, hDp))
    return v
}

/** a tappable square that always gives a 48dp target around a small icon */
fun iconButton(c: Context, kind: String, col: Int, sizeDp: Int = 24): FrameLayout {
    val f = FrameLayout(c)
    f.addView(IconView(c, kind, col), FrameLayout.LayoutParams(dp(c, sizeDp.toFloat()), dp(c, sizeDp.toFloat()), Gravity.CENTER))
    f.layoutParams = LinearLayout.LayoutParams(dp(c, 48f), dp(c, 48f))
    return f
}

class SackView(c: Context, val p: Pal) : View(c) {
    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val s = Math.min(w, h)
        val cx = w / 2f; val cy = h / 2f
        val pts = floatArrayOf(
            0.36f, 0.22f, 0.64f, 0.22f, 0.66f, 0.34f, 0.82f, 0.50f, 0.92f, 0.69f,
            0.90f, 0.87f, 0.81f, 0.97f, 0.19f, 0.97f, 0.10f, 0.87f, 0.08f, 0.69f,
            0.18f, 0.50f, 0.34f, 0.34f
        )
        val path = Path()
        path.moveTo(cx + (pts[0] - 0.5f) * s, cy + (pts[1] - 0.5f) * s)
        var i = 2
        while (i < pts.size) {
            path.lineTo(cx + (pts[i] - 0.5f) * s, cy + (pts[i + 1] - 0.5f) * s)
            i += 2
        }
        path.close()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = p.onBar
        canvas.drawPath(path, paint)
        paint.color = p.special
        canvas.drawRoundRect(
            RectF(cx + (0.325f - 0.5f) * s, cy + (0.255f - 0.5f) * s, cx + (0.675f - 0.5f) * s, cy + (0.345f - 0.5f) * s),
            s * 0.05f, s * 0.05f, paint
        )
    }
}

class IconView(c: Context, val kind: String, val col: Int) : View(c) {
    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val s = Math.min(w, h)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = col
        p.style = Paint.Style.STROKE
        p.strokeWidth = Math.max(dp(context, 2f).toFloat(), s * 0.095f)
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        when (kind) {
            "home" -> {
                canvas.drawLine(cx - s * 0.36f, cy, cx, cy - s * 0.32f, p)
                canvas.drawLine(cx, cy - s * 0.32f, cx + s * 0.36f, cy, p)
                canvas.drawRect(cx - s * 0.22f, cy, cx + s * 0.22f, cy + s * 0.32f, p)
            }
            "list" -> {
                for (i in 0..2) {
                    val y = cy - s * 0.24f + i * s * 0.24f
                    canvas.drawLine(cx - s * 0.34f, y, cx + s * 0.34f, y, p)
                }
            }
            "wallet" -> {
                canvas.drawRoundRect(
                    RectF(cx - s * 0.36f, cy - s * 0.24f, cx + s * 0.36f, cy + s * 0.24f),
                    s * 0.10f, s * 0.10f, p
                )
                canvas.drawLine(cx + s * 0.10f, cy, cx + s * 0.36f, cy, p)
            }
            "back" -> {
                canvas.drawLine(cx - s * 0.14f, cy - s * 0.30f, cx - s * 0.44f, cy, p)
                canvas.drawLine(cx - s * 0.44f, cy, cx - s * 0.14f, cy + s * 0.30f, p)
            }
            "sliders" -> {
                val xs = floatArrayOf(0.10f, 0.52f, 0.30f)
                for (i in 0..2) {
                    val y = cy - s * 0.28f + i * s * 0.28f
                    canvas.drawLine(cx - s * 0.36f, y, cx + s * 0.36f, y, p)
                    val kx = cx - s * 0.36f + s * 0.72f * xs[i]
                    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
                    fill.color = col
                    fill.style = Paint.Style.FILL
                    canvas.drawCircle(kx, y, s * 0.10f, fill)
                }
            }
            "people" -> {
                canvas.drawCircle(cx - s * 0.14f, cy - s * 0.18f, s * 0.15f, p)
                canvas.drawArc(RectF(cx - s * 0.40f, cy, cx + s * 0.12f, cy + s * 0.44f), 180f, 180f, false, p)
                canvas.drawCircle(cx + s * 0.21f, cy - s * 0.10f, s * 0.11f, p)
                canvas.drawArc(RectF(cx + s * 0.08f, cy + s * 0.06f, cx + s * 0.44f, cy + s * 0.40f), 180f, 180f, false, p)
            }
            "target" -> {
                canvas.drawCircle(cx, cy, s * 0.33f, p)
                canvas.drawCircle(cx, cy, s * 0.19f, p)
                val f = Paint(Paint.ANTI_ALIAS_FLAG)
                f.color = col
                f.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, s * 0.06f, f)
            }
            "coin" -> {
                canvas.drawCircle(cx, cy, s * 0.32f, p)
                canvas.drawCircle(cx, cy, s * 0.19f, p)
            }
            else -> {
                val heights = floatArrayOf(0.16f, 0.30f, 0.44f)
                for (i in 0..2) {
                    val x = cx - s * 0.24f + i * s * 0.24f
                    canvas.drawLine(x, cy + s * 0.30f, x, cy + s * 0.30f - heights[i] * s, p)
                }
            }
        }
    }
}

class ChevronView(c: Context, val col: Int) : View(c) {
    override fun onDraw(canvas: Canvas) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = col
        p.style = Paint.Style.STROKE
        p.strokeWidth = dp(context, 2.2f).toFloat()
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val k = Math.min(w, h) * 0.32f
        canvas.drawLine(cx + k * 0.6f, cy - k, cx - k * 0.5f, cy, p)
        canvas.drawLine(cx - k * 0.5f, cy, cx + k * 0.6f, cy + k, p)
    }
}

class TrackView(c: Context, val ratio: Float, val fill: Int, val back: Int) : View(c) {
    override fun onDraw(canvas: Canvas) {
        val h = dp(context, 5f).toFloat()
        val top = (height - h) / 2f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = back
        canvas.drawRoundRect(RectF(0f, top, width.toFloat(), top + h), h / 2f, h / 2f, p)
        val r = Math.max(0f, Math.min(1f, ratio))
        if (r > 0f) {
            p.color = fill
            canvas.drawRoundRect(RectF(0f, top, Math.max(h, width * r), top + h), h / 2f, h / 2f, p)
        }
    }
}

class DayLine(c: Context, val p: Pal, var days: Map<Int, Long>, var total: Int, var today: Int) : View(c) {
    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val labelH = dp(context, 18f).toFloat()
        val base = h - labelH
        val tw = dp(context, 4f).toFloat()
        val maxH = base - dp(context, 4f)
        val n = Math.max(1, total)
        val pitch = if (n > 1) (w - tw) / (n - 1) else w
        var max = 1L
        for ((k, v) in days) if (k <= today && v > max) max = v
        val p1 = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 1..n) {
            val x = w - (i - 1) * pitch - tw
            val v = days[i] ?: 0L
            val bh = dp(context, 2f) + (maxH - dp(context, 2f)) * (v.toFloat() / max)
            when {
                i < today -> {
                    p1.color = mix(p.onAccent, p.accent, 0.40f)
                    canvas.drawRoundRect(RectF(x, base - bh, x + tw, base), tw / 2f, tw / 2f, p1)
                }
                i == today -> {
                    p1.color = p.onAccent
                    canvas.drawRoundRect(RectF(x - tw * 0.4f, base - bh, x + tw * 1.4f, base), tw / 2f, tw / 2f, p1)
                }
                else -> {
                    p1.color = mix(p.onAccent, p.accent, 0.74f)
                    canvas.drawRoundRect(RectF(x, base - dp(context, 2f), x + tw, base), tw / 2f, tw / 2f, p1)
                }
            }
        }
        val tp = Paint(Paint.ANTI_ALIAS_FLAG)
        tp.textSize = dp(context, 11f).toFloat()
        tp.textAlign = Paint.Align.CENTER
        tp.color = mix(p.onAccent, p.accent, 0.25f)
        canvas.drawText("1", w - tw / 2, h - dp(context, 3f).toFloat(), tp)
        canvas.drawText(n.toString(), tw / 2, h - dp(context, 3f).toFloat(), tp)
        tp.color = p.onAccent
        canvas.drawText(today.toString(), w - (today - 1) * pitch - tw / 2, h - dp(context, 3f).toFloat(), tp)
    }
}

class Screen(val act: Activity, val p: Pal, val db: Db, val root: FrameLayout, val content: LinearLayout)

fun buildScreen(act: Activity, back: Boolean, active: String): Screen {
    val p = Theme.of(act)
    act.window.statusBarColor = p.bar
    val db = Db(act)
    val root = FrameLayout(act)
    root.layoutDirection = View.LAYOUT_DIRECTION_RTL
    root.setBackgroundColor(p.ground)

    val screenW = act.resources.displayMetrics.widthPixels
    val colW = Math.min(screenW - dp(act, 24f), dp(act, MAXW))

    // ---- app bar ----
    val bar = vrow(act)
    bar.setBackgroundColor(p.bar)
    bar.setPadding(dp(act, 12f), 0, dp(act, 12f), 0)
    bar.addView(SackView(act, p), lp(dp(act, 28f), dp(act, 28f)))
    val word = text(act, "شوال", 22f, p.onBar, true)
    word.typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    val wlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    wlp.marginStart = dp(act, 8f)
    bar.addView(word, wlp)
    bar.addView(View(act), lp(0, 0, 1f))
    bar.addView(text(act, monthTitle(), 13f, mix(p.onBar, p.bar, 0.25f)))
    val ib = iconButton(act, if (back) "back" else "sliders", p.onBar, if (back) 24 else 24)
    bar.addView(ib)
    ib.setOnClickListener {
        if (back) act.finish() else act.startActivity(Intent(act, SettingsActivity::class.java))
    }
    root.addView(bar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 56f), Gravity.TOP))

    // ---- body, centred and capped on wide screens ----
    val scroll = ScrollView(act)
    scroll.isFillViewport = true
    scroll.clipToPadding = false
    val holder = vrow(act)
    holder.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
    val content = vcol(act)
    content.setPadding(dp(act, 14f), dp(act, 14f), dp(act, 14f), dp(act, 18f))
    holder.addView(content, LinearLayout.LayoutParams(colW, ViewGroup.LayoutParams.WRAP_CONTENT))
    scroll.addView(holder, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    val slp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    slp.topMargin = dp(act, 56f)
    slp.bottomMargin = dp(act, 86f)
    root.addView(scroll, slp)

    // ---- bottom bar: five slots with زود in the middle, as approved ----
    val bb = vrow(act)
    bb.background = shape(act, p.surface, 26f, p.border, 1f)
    bb.elevation = dp(act, 10f).toFloat()
    bb.setPadding(dp(act, 5f), 0, dp(act, 5f), 0)
    val slots = arrayOf("الرئيسية", "الحركات", "زود", "المحافظ", "التقارير")
    val kinds = arrayOf("home", "list", "plus", "wallet", "chart")
    for (i in slots.indices) {
        val name = slots[i]
        if (name == "زود") {
            val cell = vcol(act)
            cell.gravity = Gravity.CENTER
            val disc = FrameLayout(act)
            disc.background = shape(act, p.accent, 21f)
            disc.elevation = dp(act, 8f).toFloat()
            val plus = text(act, "+", 24f, p.onAccent, false)
            plus.gravity = Gravity.CENTER
            plus.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            disc.addView(
                plus,
                FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            )
            cell.addView(disc, lp(dp(act, 42f), dp(act, 42f)))
            val zl = text(act, "زود", 10f, p.accent, true)
            val zlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            zlp.topMargin = dp(act, 3f)
            cell.addView(zl, zlp)
            cell.layoutParams = lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
            cell.setOnClickListener { act.startActivity(Intent(act, AddActivity::class.java)) }
            tap(cell, p.accent)
            bb.addView(cell)
            continue
        }
        val on = name == active
        val col = if (on) p.accent else p.muted
        val cell = vcol(act)
        cell.gravity = Gravity.CENTER
        val pillBox = vcol(act)
        pillBox.gravity = Gravity.CENTER
        pillBox.setPadding(dp(act, 14f), dp(act, 6f), dp(act, 14f), dp(act, 6f))
        if (on) pillBox.background = shape(act, p.trackBg, 18f)
        pillBox.addView(IconView(act, kinds[i], col), lp(dp(act, 23f), dp(act, 23f)))
        val lb = text(act, name, 10.5f, col, on)
        val llp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        llp.topMargin = dp(act, 2f)
        pillBox.addView(lb, llp)
        cell.addView(pillBox)
        cell.layoutParams = lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        cell.setOnClickListener {
            when (name) {
                "الرئيسية" -> if (act !is MainActivity) act.startActivity(
                    Intent(act, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
                "المحافظ" -> if (act !is WalletsActivity) act.startActivity(Intent(act, WalletsActivity::class.java))
                "الحركات" -> if (act !is TxsActivity) act.startActivity(Intent(act, TxsActivity::class.java))
                else -> if (act !is ReportsActivity) act.startActivity(Intent(act, ReportsActivity::class.java))
            }
        }
        bb.addView(cell)
    }
    val blp = FrameLayout.LayoutParams(colW, dp(act, 76f), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
    blp.bottomMargin = dp(act, 10f)
    root.addView(bb, blp)

    act.setContentView(root)
    return Screen(act, p, db, root, content)
}

fun sectionLabel(c: Context, p: Pal, s: String): TextView {
    val t = text(c, s, 13f, p.muted, true)
    t.setPadding(0, dp(c, 16f), 0, dp(c, 8f))
    return t
}

fun pill(c: Context, p: Pal, label: String, filled: Boolean, onClick: () -> Unit): TextView {
    val t = text(c, label, 15f, if (filled) p.onAccent else p.accent, true)
    t.gravity = Gravity.CENTER
    t.setPadding(dp(c, 18f), dp(c, 13f), dp(c, 18f), dp(c, 13f))
    t.minimumHeight = dp(c, 48f)
    t.background = if (filled) shape(c, p.accent, 18f) else shape(c, p.surface, 18f, p.accent, 1.2f)
    t.setOnClickListener { onClick() }
    tap(t, if (filled) 0xFFFFFFFF.toInt() else p.accent)
    return t
}

/** a row that opens something: title, note, big chevron, 56dp tall */
fun navRow(c: Context, p: Pal, title: String, note: String, onClick: () -> Unit): View {
    val row = card(c, p)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    row.setPadding(dp(c, 12f), dp(c, 12f), dp(c, 6f), dp(c, 12f))
    row.minimumHeight = dp(c, 60f)
    val box = vcol(c)
    box.addView(text(c, title, 16f, p.ink, true))
    if (note.isNotEmpty()) {
        val n = text(c, note, 12f, p.muted)
        val nlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(c, 4f)
        box.addView(n, nlp)
    }
    val blp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    blp.marginStart = dp(c, 12f)
    row.addView(box, blp)
    val ch = FrameLayout(c)
    ch.addView(ChevronView(c, p.muted), FrameLayout.LayoutParams(dp(c, 20f), dp(c, 24f), Gravity.CENTER))
    row.addView(ch, lp(dp(c, 40f), dp(c, 48f)))
    row.setOnClickListener { onClick() }
    tap(row, p.ink)
    return row
}

fun dialogBox(c: Context, p: Pal): LinearLayout {
    val box = vcol(c)
    box.layoutDirection = View.LAYOUT_DIRECTION_RTL
    box.setPadding(dp(c, 20f), dp(c, 8f), dp(c, 20f), dp(c, 12f))
    return box
}

fun showDialog(act: Activity, title: String, box: View, okLabel: String, onOk: () -> Unit) {
    val p = Theme.of(act)
    val sc = ScrollView(act)
    sc.addView(box)
    val d = AlertDialog.Builder(act).setTitle(title).setView(sc)
        .setPositiveButton(okLabel) { _, _ -> onOk() }
        .setNegativeButton("إلغاء", null)
        .create()
    d.setOnShowListener {
        d.window?.decorView?.layoutDirection = View.LAYOUT_DIRECTION_RTL
        d.window?.setBackgroundDrawable(shape(act, p.surface, 16f))
        d.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(p.accent)
        d.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(p.muted)
    }
    d.show()
}
