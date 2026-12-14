package com.shawal.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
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
    e.background = shape(c, p.ground, 12f, p.border, 1f)
    e.setPadding(dp(c, 14f), dp(c, 12f), dp(c, 14f), dp(c, 12f))
    e.minimumHeight = dp(c, 48f)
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
            box.setPadding(dp(this, 16f), dp(this, 16f), dp(this, 16f), dp(this, 16f))
            box.addView(text(this, "لسه مفيش محفظة", 16f, p.ink, true))
            val h = text(this, "ابدأ بمحفظة واحدة: الكاش اللي في إيدك، أو فودافون كاش، أو حساب البنك.", 12f, p.muted)
            val hlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 8f)
            box.addView(h, hlp)
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        } else {
            val box = card(this, p)
            for (i in ws.indices) {
                val w = ws[i]
                val row = vcol(this)
                row.setPadding(dp(this, 14f), dp(this, 13f), dp(this, 14f), dp(this, 13f))
                val top = vrow(this)
                top.addView(text(this, w.name, 17f, p.ink, true))
                top.addView(View(this), lp(0, 0, 1f))
                top.addView(moneyPair(this, w.balance, 19f, p.ink, p.muted, 12f))
                row.addView(top)
                val bot = vrow(this)
                bot.addView(text(this, w.kind, 12f, p.muted))
                bot.addView(View(this), lp(0, 0, 1f))
                if (w.delta != 0L) {
                    val d = text(this, (if (w.delta > 0) "+" else "-") + money(Math.abs(w.delta)), 12f,
                        if (w.delta > 0) p.good else p.bad, true)
                    bot.addView(d)
                    bot.addView(text(this, " الشهر ده", 12f, p.muted))
                }
                val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                blp.topMargin = dp(this, 6f)
                row.addView(bot, blp)
                box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                if (i < ws.size - 1) box.addView(divider(this, p))
            }
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        val b = pill(this, p, "محفظة جديدة", false) { addWallet() }
        val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        blp.topMargin = dp(this, 14f)
        c.addView(b, blp)

        val note = text(this, "الرصيد = بداية المحفظة + اللي دخل - اللي اتصرف", 12f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        c.addView(note, nlp)
    }

    private fun addWallet() {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        val name = inputBox(this, p, "اسم المحفظة", false)
        box.addView(name, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f)))
        val opening = inputBox(this, p, "الفلوس اللي فيها دلوقتي", true)
        val olp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        olp.topMargin = dp(this, 10f)
        box.addView(opening, olp)
        box.addView(text(this, "نوع المحفظة", 12f, p.muted))
        val kinds = arrayOf("كاش", "فودافون كاش", "بنك")
        var kind = kinds[0]
        box.addView(chipsRow(this, p, kinds, 0) { kind = kinds[it] })
        showDialog(this, "محفظة جديدة", box, "أضف") {
            val n = name.text.toString().trim()
            if (n.isEmpty()) {
                Toast.makeText(this, "اكتب اسم المحفظة", Toast.LENGTH_SHORT).show()
            } else {
                Db(this).addWallet(n, kind, parseMoney(opening.text.toString()))
                draw()
            }
        }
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
        val opts = arrayOf("زي الموبايل", "فاتح", "غامق")
        val mode = Theme.mode(this)
        for (i in opts.indices) {
            val row = vrow(this)
            row.setPadding(dp(this, 14f), dp(this, 15f), dp(this, 14f), dp(this, 15f))
            row.minimumHeight = dp(this, 54f)
            row.addView(text(this, opts[i], 16f, p.ink, mode == i))
            row.addView(View(this), lp(0, 0, 1f))
            if (mode == i) {
                val chk = View(this)
                chk.background = shape(this, p.accent, 5f)
                row.addView(chk, lp(dp(this, 10f), dp(this, 10f)))
            }
            row.setOnClickListener {
                Theme.setMode(this, i)
                val i2 = Intent(this, MainActivity::class.java)
                i2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(i2)
                finish()
            }
            box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (i < opts.size - 1) box.addView(divider(this, p))
        }
        c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        c.addView(sectionLabel(this, p, "عن التطبيق"))
        val about = card(this, p)
        about.setPadding(dp(this, 14f), dp(this, 14f), dp(this, 14f), dp(this, 14f))
        about.addView(text(this, "شوال 0.2.0", 16f, p.ink, true))
        val l1 = text(this, "أندرويد 7 وأحدث. كل الأرقام محفوظة في قاعدة بيانات على الموبايل، مفيش نت ولا حساب.", 12f, p.muted)
        val l1p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        l1p.topMargin = dp(this, 6f)
        about.addView(l1, l1p)
        c.addView(about, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
}
