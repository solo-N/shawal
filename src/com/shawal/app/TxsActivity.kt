package com.shawal.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Toast

class TxsActivity : Activity() {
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
        val s = buildScreen(this, true, "الحركات")
        val p = s.p
        val c = s.content
        val db = s.db
        val rows = db.txnsThisMonth()

        if (rows.isEmpty()) {
            val box = card(this, p)
            box.setPadding(dp(this, 16f), dp(this, 18f), dp(this, 16f), dp(this, 18f))
            box.addView(text(this, "مفيش حركات الشهر ده", 17f, p.ink, true))
            val h = text(this, "أول ما تسجل مصروف هيبان هنا، وتقدر تشيله لو غلطت.", 12f, p.muted)
            val hlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 8f)
            box.addView(h, hlp)
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            return
        }

        val box = card(this, p)
        box.setPadding(dp(this, 14f), dp(this, 4f), dp(this, 14f), dp(this, 4f))
        for (i in rows.indices) {
            val t = rows[i]
            val row = vrow(this)
            row.setPadding(0, dp(this, 11f), 0, dp(this, 11f))
            val box2 = vcol(this)
            box2.addView(text(this, t.cat, 15f, p.ink, true))
            val sub = text(this, t.wallet + " · " + t.day + "/" + t.month, 11f, p.muted)
            val slp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            slp.topMargin = dp(this, 3f)
            box2.addView(sub, slp)
            row.addView(box2, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(moneyPair(this, t.cents, 16f, p.bad, p.muted, 10f))
            val del = text(this, "حذف", 11f, p.bad, true)
            del.gravity = Gravity.CENTER
            val dlp = lp(dp(this, 46f), dp(this, 34f))
            dlp.marginStart = dp(this, 10f)
            del.setOnClickListener {
                db.deleteTxn(t.id)
                Toast.makeText(this, "اتشال", Toast.LENGTH_SHORT).show()
                draw()
            }
            row.addView(del, dlp)
            box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (i < rows.size - 1) {
                val line = View(this)
                line.setBackgroundColor(p.border)
                box.addView(line, lp(ViewGroup.LayoutParams.MATCH_PARENT, 1))
            }
        }
        c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        val note = text(this, "اضغط حذف على أي حركة غلط تشيلها", 11f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        c.addView(note, nlp)
    }
}
