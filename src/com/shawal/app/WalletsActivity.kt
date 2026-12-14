package com.shawal.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import java.math.BigDecimal

fun parseMoney(s: String): Long {
    val t = s.trim().replace(",", "").replace("٫", ".")
    if (t.isEmpty()) return 0
    return try {
        BigDecimal(t).multiply(BigDecimal(100)).setScale(0, java.math.RoundingMode.HALF_UP).toLong()
    } catch (e: Exception) {
        0L
    }
}

fun inputBox(c: android.content.Context, p: Pal, hint: String, numeric: Boolean): EditText {
    val e = EditText(c)
    e.hint = hint
    e.setTextSize(16f)
    e.setTextColor(p.ink)
    e.setHintTextColor(p.muted)
    e.background = shape(c, p.ground, 10f, p.border, 1f)
    e.setPadding(dp(c, 12f), dp(c, 12f), dp(c, 12f), dp(c, 12f))
    e.inputType = if (numeric) InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
    else InputType.TYPE_CLASS_TEXT
    e.layoutDirection = View.LAYOUT_DIRECTION_RTL
    e.gravity = Gravity.START or Gravity.CENTER_VERTICAL
    return e
}

class WalletsActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Theme.apply(this)
    }

    override fun onResume() {
        super.onResume()
        Theme.apply(this)
        draw()
    }

    private fun draw() {
        val s = buildScreen(this, true, "المحافظ")
        val p = s.p
        val c = s.content
        val db = s.db
        val ws = db.wallets()

        if (ws.isEmpty()) {
            val box = card(this, p)
            box.setPadding(dp(this, 16f), dp(this, 18f), dp(this, 16f), dp(this, 18f))
            box.addView(text(this, "لسه مفيش محفظة", 17f, p.ink, true))
            val h = text(this, "ابدأ بمحفظة واحدة: الكاش اللي في إيدك، أو فودافون كاش، أو حساب البنك.", 12f, p.muted)
            val hlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 8f)
            box.addView(h, hlp)
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        } else {
            val box = card(this, p)
            box.setPadding(dp(this, 14f), dp(this, 4f), dp(this, 14f), dp(this, 4f))
            for (i in ws.indices) {
                val w = ws[i]
                val row = vcol(this)
                val top = vrow(this)
                top.addView(text(this, w.name, 16f, p.ink, true))
                top.addView(View(this), lp(0, 0, 1f))
                top.addView(moneyPair(this, w.balance, 19f, p.ink, p.muted, 11f))
                row.addView(top)
                val bot = vrow(this)
                bot.addView(text(this, w.kind, 11f, p.muted))
                bot.addView(View(this), lp(0, 0, 1f))
                if (w.delta != 0L) {
                    val d = text(this, (if (w.delta > 0) "+" else "−") + money(Math.abs(w.delta)), 11f,
                        if (w.delta > 0) p.good else p.bad, true)
                    bot.addView(d)
                    val dl = text(this, " الشهر ده", 11f, p.muted)
                    bot.addView(dl)
                }
                val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                blp.topMargin = dp(this, 5f)
                row.addView(bot, blp)
                row.setPadding(0, dp(this, 12f), 0, dp(this, 12f))
                box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                if (i < ws.size - 1) {
                    val line = View(this)
                    line.setBackgroundColor(p.border)
                    box.addView(line, lp(ViewGroup.LayoutParams.MATCH_PARENT, 1))
                }
            }
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        val b = pill(this, p, "محفظة جديدة", false) { addWallet() }
        val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        blp.topMargin = dp(this, 12f)
        c.addView(b, blp)

        val note = text(this, "الرصيد = بداية المحفظة + اللي دخل − اللي اتصرف", 11f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        c.addView(note, nlp)
    }

    private fun addWallet() {
        val p = Theme.of(this)
        val box = vcol(this)
        box.setPadding(dp(this, 18f), dp(this, 12f), dp(this, 18f), dp(this, 4f))
        box.layoutDirection = View.LAYOUT_DIRECTION_RTL
        val name = inputBox(this, p, "اسم المحفظة", false)
        box.addView(name, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 48f)))
        val opening = inputBox(this, p, "الفلوس اللي فيها دلوقتي", true)
        val olp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 48f))
        olp.topMargin = dp(this, 8f)
        box.addView(opening, olp)
        val kinds = arrayOf("كاش", "فودافون كاش", "بنك")
        var kind = kinds[0]
        val kr = vrow(this)
        val chips = ArrayList<android.widget.TextView>()
        for (k in kinds) {
            val ch = text(this, k, 12f, p.muted, true)
            ch.gravity = Gravity.CENTER
            ch.setPadding(dp(this, 12f), dp(this, 8f), dp(this, 12f), dp(this, 8f))
            ch.background = shape(this, p.surface, 14f, p.border, 1f)
            val chlp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            chlp.marginStart = dp(this, 6f)
            chlp.topMargin = dp(this, 10f)
            ch.setOnClickListener {
                kind = k
                for (x in chips) {
                    x.setTextColor(p.muted)
                    x.background = shape(this, p.surface, 14f, p.border, 1f)
                }
                ch.setTextColor(p.accent)
                ch.background = shape(this, p.surface, 14f, p.accent, 1.5f)
            }
            chips.add(ch)
            kr.addView(ch, chlp)
        }
        chips[0].setTextColor(p.accent)
        chips[0].background = shape(this, p.surface, 14f, p.accent, 1.5f)
        box.addView(kr)

        AlertDialog.Builder(this)
            .setTitle("محفظة جديدة")
            .setView(box)
            .setPositiveButton("أضف") { _, _ ->
                val n = name.text.toString().trim()
                if (n.isEmpty()) {
                    Toast.makeText(this, "اكتب اسم المحفظة", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                Db(this).addWallet(n, kind, parseMoney(opening.text.toString()))
                draw()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}

class SoonActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Theme.apply(this)
        val s = buildScreen(this, true, "")
        val p = s.p
        val title = intent.getStringExtra("title") ?: "قريباً"
        val box = card(this, p)
        box.setPadding(dp(this, 18f), dp(this, 22f), dp(this, 18f), dp(this, 22f))
        box.addView(text(this, title, 19f, p.ink, true))
        val t = text(this, "قريباً", 15f, p.special, true)
        val tlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        tlp.topMargin = dp(this, 8f)
        box.addView(t, tlp)
        val n = text(this, "الشاشة دي مش في أول نسخة. اللي شغال دلوقتي: البداية، المحافظ، مصروف جديد، وميزانية الشهر.", 12f, p.muted)
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        box.addView(n, nlp)
        s.content.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
}

class SettingsActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Theme.apply(this)
        draw()
    }

    private fun draw() {
        val s = buildScreen(this, true, "")
        val p = s.p
        val c = s.content
        c.addView(sectionLabel(this, p, "الشكل"))
        val box = card(this, p)
        box.setPadding(dp(this, 14f), dp(this, 4f), dp(this, 14f), dp(this, 4f))
        val opts = arrayOf("زي الموبايل", "فاتح", "غامق")
        val mode = Theme.mode(this)
        for (i in opts.indices) {
            val row = vrow(this)
            row.setPadding(0, dp(this, 14f), 0, dp(this, 14f))
            row.addView(text(this, opts[i], 15f, p.ink, mode == i))
            row.addView(View(this), lp(0, 0, 1f))
            if (mode == i) {
                val chk = View(this)
                chk.background = shape(this, p.accent, 5f)
                row.addView(chk, lp(dp(this, 10f), dp(this, 10f)))
            }
            row.setOnClickListener {
                Theme.setMode(this, i)
                val i2 = android.content.Intent(this, MainActivity::class.java)
                i2.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i2)
                finish()
            }
            box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (i < opts.size - 1) {
                val line = View(this)
                line.setBackgroundColor(p.border)
                box.addView(line, lp(ViewGroup.LayoutParams.MATCH_PARENT, 1))
            }
        }
        c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        c.addView(sectionLabel(this, p, "عن التطبيق"))
        val about = card(this, p)
        about.setPadding(dp(this, 14f), dp(this, 14f), dp(this, 14f), dp(this, 14f))
        about.addView(text(this, "شوال 0.1.0", 15f, p.ink, true))
        val l1 = text(this, "الأندرويد 7 وأحدث. كل الأرقام محفوظة في قاعدة بيانات على الموبايل، مفيش نت ولا حساب.", 12f, p.muted)
        val l1p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        l1p.topMargin = dp(this, 6f)
        about.addView(l1, l1p)
        c.addView(about, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
}
