package com.shawal.app

import android.app.Activity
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

fun card(c: Context, p: Pal, radiusDp: Float = 12f): LinearLayout {
    val l = vcol(c)
    l.background = shape(c, p.surface, radiusDp, p.border, 1f)
    return l
}

fun heroCard(c: Context, p: Pal, radiusDp: Float = 12f): LinearLayout {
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
    val s = text(c, "ج.م", if (suffixSp > 0f) suffixSp else sizeSp * 0.42f, suffixColor, true)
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
        p.strokeWidth = Math.max(dp(context, 1.6f).toFloat(), s * 0.09f)
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        when (kind) {
            "home" -> {
                canvas.drawLine(cx - s * 0.34f, cy, cx, cy - s * 0.30f, p)
                canvas.drawLine(cx, cy - s * 0.30f, cx + s * 0.34f, cy, p)
                canvas.drawRect(cx - s * 0.21f, cy, cx + s * 0.21f, cy + s * 0.30f, p)
            }
            "list" -> {
                for (i in 0..2) {
                    val y = cy - s * 0.20f + i * s * 0.20f
                    canvas.drawLine(cx - s * 0.32f, y, cx + s * 0.32f, y, p)
                }
            }
            "wallet" -> {
                canvas.drawRoundRect(
                    RectF(cx - s * 0.34f, cy - s * 0.22f, cx + s * 0.34f, cy + s * 0.22f),
                    s * 0.10f, s * 0.10f, p
                )
                canvas.drawLine(cx + s * 0.08f, cy, cx + s * 0.34f, cy, p)
            }
            "back" -> {
                canvas.drawLine(cx - s * 0.16f, cy - s * 0.26f, cx - s * 0.40f, cy, p)
                canvas.drawLine(cx - s * 0.40f, cy, cx - s * 0.16f, cy + s * 0.26f, p)
            }
            "gear" -> {
                canvas.drawCircle(cx, cy, s * 0.16f, p)
                for (i in 0..7) {
                    val a = Math.PI * i / 4.0
                    val x1 = cx + Math.cos(a).toFloat() * s * 0.28f
                    val y1 = cy + Math.sin(a).toFloat() * s * 0.28f
                    val x2 = cx + Math.cos(a).toFloat() * s * 0.42f
                    val y2 = cy + Math.sin(a).toFloat() * s * 0.42f
                    canvas.drawLine(x1, y1, x2, y2, p)
                }
            }
            else -> {
                val heights = floatArrayOf(0.14f, 0.26f, 0.38f)
                for (i in 0..2) {
                    val x = cx - s * 0.22f + i * s * 0.22f
                    canvas.drawLine(x, cy + s * 0.28f, x, cy + s * 0.28f - heights[i] * s, p)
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
        p.strokeWidth = dp(context, 1.8f).toFloat()
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val k = Math.min(w, h) * 0.30f
        canvas.drawLine(cx + k * 0.6f, cy - k, cx - k * 0.5f, cy, p)
        canvas.drawLine(cx - k * 0.5f, cy, cx + k * 0.6f, cy + k, p)
    }
}

class TrackView(c: Context, val ratio: Float, val fill: Int, val back: Int) : View(c) {
    override fun onDraw(canvas: Canvas) {
        val h = dp(context, 4f).toFloat()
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
        val labelH = dp(context, 15f).toFloat()
        val base = h - labelH
        val tw = dp(context, 3f).toFloat()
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
                    p1.color = mix(p.onAccent, p.accent, 0.45f)
                    canvas.drawRoundRect(RectF(x, base - bh, x + tw, base), tw / 2f, tw / 2f, p1)
                }
                i == today -> {
                    p1.color = p.onAccent
                    canvas.drawRoundRect(RectF(x - tw * 0.4f, base - bh, x + tw * 1.4f, base), tw / 2f, tw / 2f, p1)
                }
                else -> {
                    p1.color = mix(p.onAccent, p.accent, 0.78f)
                    canvas.drawRoundRect(RectF(x, base - dp(context, 2f), x + tw, base), tw / 2f, tw / 2f, p1)
                }
            }
        }
        val tp = Paint(Paint.ANTI_ALIAS_FLAG)
        tp.textSize = dp(context, 9f).toFloat()
        tp.textAlign = Paint.Align.CENTER
        tp.color = mix(p.onAccent, p.accent, 0.35f)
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

    val bar = vrow(act)
    bar.setBackgroundColor(p.bar)
    bar.setPadding(dp(act, 16f), 0, dp(act, 16f), 0)
    bar.addView(SackView(act, p), lp(dp(act, 24f), dp(act, 24f)))
    val word = text(act, "شوال", 20f, p.onBar, true)
    word.typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    val wlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    wlp.marginStart = dp(act, 8f)
    bar.addView(word, wlp)
    bar.addView(View(act), lp(0, 0, 1f))
    bar.addView(text(act, monthTitle(), 11.5f, mix(p.onBar, p.bar, 0.30f)))
    val ib = IconView(act, if (back) "back" else "gear", p.onBar)
    val ilp = lp(dp(act, 20f), dp(act, 20f))
    ilp.marginStart = dp(act, 12f)
    bar.addView(ib, ilp)
    ib.setOnClickListener {
        if (back) act.finish() else act.startActivity(Intent(act, SettingsActivity::class.java))
    }
    root.addView(bar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 52f), Gravity.TOP))

    val scroll = ScrollView(act)
    scroll.isFillViewport = true
    scroll.clipToPadding = false
    val content = vcol(act)
    content.setPadding(dp(act, 16f), dp(act, 14f), dp(act, 16f), dp(act, 18f))
    scroll.addView(content, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    val slp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    slp.topMargin = dp(act, 52f)
    slp.bottomMargin = dp(act, 84f)
    root.addView(scroll, slp)

    val bb = vrow(act)
    bb.background = shape(act, p.surface, 18f, p.border, 1f)
    bb.elevation = dp(act, 10f).toFloat()
    val tabs = arrayOf("الرئيسية", "الحركات", "المحافظ", "التقارير")
    val kinds = arrayOf("home", "list", "wallet", "chart")
    for (i in tabs.indices) {
        val on = tabs[i] == active
        val col = if (on) p.accent else p.muted
        val tab = vcol(act)
        tab.gravity = Gravity.CENTER
        tab.addView(IconView(act, kinds[i], col), lp(dp(act, 19f), dp(act, 19f)))
        val lb = text(act, tabs[i], 10.5f, col, on)
        val llp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        llp.topMargin = dp(act, 5f)
        tab.addView(lb, llp)
        if (on) {
            val dot = View(act)
            dot.background = shape(act, p.accent, 2f)
            val dlp = lp(dp(act, 4f), dp(act, 4f))
            dlp.topMargin = dp(act, 4f)
            tab.addView(dot, dlp)
        }
        tab.layoutParams = lp(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        val idx = i
        tab.setOnClickListener {
            when (tabs[idx]) {
                "الرئيسية" -> if (act !is MainActivity) act.startActivity(
                    Intent(act, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                )
                "المحافظ" -> if (act !is WalletsActivity) act.startActivity(Intent(act, WalletsActivity::class.java))
                "الحركات" -> act.startActivity(Intent(act, SoonActivity::class.java).putExtra("title", "الحركات"))
                else -> act.startActivity(Intent(act, SoonActivity::class.java).putExtra("title", "التقارير"))
            }
        }
        bb.addView(tab)
    }
    val blp = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(act, 60f), Gravity.BOTTOM)
    blp.setMargins(dp(act, 10f), 0, dp(act, 10f), dp(act, 10f))
    root.addView(bb, blp)

    val fab = FrameLayout(act)
    fab.background = shape(act, p.accent, 28f)
    fab.elevation = dp(act, 8f).toFloat()
    val plus = text(act, "+", 24f, p.onAccent, false)
    plus.gravity = Gravity.CENTER
    plus.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    fab.addView(plus, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    val flp = FrameLayout.LayoutParams(dp(act, 54f), dp(act, 54f), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
    flp.bottomMargin = dp(act, 42f)
    root.addView(fab, flp)
    fab.setOnClickListener { act.startActivity(Intent(act, AddActivity::class.java)) }

    act.setContentView(root)
    return Screen(act, p, db, root, content)
}

fun soonRow(c: Context, p: Pal, name: String, note: String, onClick: () -> Unit): View {
    val row = card(c, p)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    row.setPadding(dp(c, 14f), dp(c, 12f), dp(c, 12f), dp(c, 12f))
    val box = vcol(c)
    box.addView(text(c, name, 15f, p.ink, true))
    val n = text(c, note, 11f, p.muted)
    val nlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    nlp.topMargin = dp(c, 3f)
    box.addView(n, nlp)
    val blp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    blp.marginStart = dp(c, 12f)
    row.addView(box, blp)
    row.addView(ChevronView(c, p.muted), lp(dp(c, 12f), dp(c, 16f)))
    row.setOnClickListener { onClick() }
    tap(row, p.ink)
    return row
}

fun pill(c: Context, p: Pal, label: String, filled: Boolean, onClick: () -> Unit): TextView {
    val t = text(c, label, 14f, if (filled) p.onAccent else p.accent, true)
    t.gravity = Gravity.CENTER
    t.setPadding(dp(c, 18f), dp(c, 11f), dp(c, 18f), dp(c, 11f))
    t.background = if (filled) shape(c, p.accent, 22f) else shape(c, p.surface, 22f, p.accent, 1f)
    t.setOnClickListener { onClick() }
    tap(t, if (filled) 0xFFFFFFFF.toInt() else p.accent)
    return t
}

fun sectionLabel(c: Context, p: Pal, s: String): TextView {
    val t = text(c, s, 12f, p.muted, true)
    t.setPadding(0, dp(c, 14f), 0, dp(c, 8f))
    return t
}
