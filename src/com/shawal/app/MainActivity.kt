package com.shawal.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import java.util.Calendar

fun atStart(v: View) {
    val l = v.layoutParams
    if (l is LinearLayout.LayoutParams) l.gravity = Gravity.START
}

fun atEnd(v: View) {
    val l = v.layoutParams
    if (l is LinearLayout.LayoutParams) l.gravity = Gravity.END
}

class MainActivity : Activity() {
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
        val s = buildScreen(this, false, "الرئيسية")
        val p = s.p
        val c = s.content
        val db = s.db

        val wallets = db.wallets()
        val total = wallets.sumOf { it.balance }
        val (inn, out) = db.monthInOut()
        val budget = db.budget()
        val spent = db.spentThisMonth()
        val days = db.daysThisMonth().associate { it.day to it.cents }
        val dim = db.daysInMonth()
        val today = db.today()

        // ---- hero ----
        val h = heroCard(this, p)
        h.setPadding(dp(this, 16f), dp(this, 14f), dp(this, 16f), dp(this, 12f))
        val hr = vrow(this)
        hr.addView(text(this, "الفلوس اللي معاك في " + wallets.size + " محافظ", 12f, p.onAccent))
        hr.addView(View(this), lp(0, 0, 1f))
        hr.addView(ChevronView(this, p.onAccent), lp(dp(this, 12f), dp(this, 16f)))
        h.addView(hr)
        val hv = moneyPair(this, total, 34f, p.onAccent, p.onAccent)
        h.addView(hv, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).also { it.topMargin = dp(this, 6f) })
        atStart(hv)
        h.setOnClickListener { startActivity(Intent(this, WalletsActivity::class.java)) }

        val io = vrow(this)
        val inBlock = vcol(this)
        val inRow = vrow(this)
        inRow.addView(num(this, money(inn), 14f, p.onAccent))
        val inLbl = text(this, "دخل الشهر", 13f, p.onAccent)
        val ilp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        ilp.marginStart = dp(this, 6f)
        inRow.addView(inLbl, ilp)
        inBlock.addView(inRow)
        val outBlock = vcol(this)
        val outRow = vrow(this)
        outRow.addView(num(this, money(out), 14f, p.onAccent))
        val outLbl = text(this, "مصروف الشهر", 13f, p.onAccent)
        val olp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        olp.marginStart = dp(this, 6f)
        outRow.addView(outLbl, olp)
        outBlock.addView(outRow)
        io.addView(inBlock, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        io.addView(outBlock, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        atStart(inBlock)
        atEnd(outBlock)
        val iolp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        iolp.topMargin = dp(this, 12f)
        h.addView(io, iolp)

        val cap = vrow(this)
        cap.addView(text(this, "فاضل " + (dim - today) + " يوم", 11f, p.onAccent))
        cap.addView(View(this), lp(0, 0, 1f))
        cap.addView(text(this, if (today > 0) "بتصرف " + money(Math.round(spent.toDouble() / today)) + " في اليوم" else "", 11f, p.onAccent))
        val clp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        clp.topMargin = dp(this, 12f)
        h.addView(cap, clp)

        val dl = DayLine(this, p, days, dim, today)
        val dllp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 46f))
        dllp.topMargin = dp(this, 4f)
        h.addView(dl, dllp)
        c.addView(h, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // ---- budget ----
        val bc = card(this, p)
        bc.setPadding(dp(this, 14f), dp(this, 12f), dp(this, 14f), dp(this, 12f))
        val br = vrow(this)
        br.addView(text(this, "ميزانية الشهر", 15f, p.ink, true))
        br.addView(View(this), lp(0, 0, 1f))
        if (budget > 0) {
            val left = budget - spent
            val mp = moneyPair(this, Math.max(0, left), 19f, p.ink, p.muted, 11f)
            br.addView(mp)
            bc.addView(br)
            val sup = vrow(this)
            sup.addView(text(this, "اتصرف " + money(spent) + " من " + money(budget), 12f, p.muted))
            sup.addView(View(this), lp(0, 0, 1f))
            sup.addView(num(this, pct(spent, budget).toString() + "%", 12f, p.accent))
            val slp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            slp.topMargin = dp(this, 6f)
            bc.addView(sup, slp)
            val tr = TrackView(this, spent.toFloat() / budget, p.accent, p.trackBg)
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
            tlp.topMargin = dp(this, 8f)
            bc.addView(tr, tlp)
        } else {
            br.addView(text(this, "لسه محددتش", 12f, p.muted))
            bc.addView(br)
            val hint = text(this, "اضغط تحدد ميزانية الشهر", 12f, p.accent, true)
            val hlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 6f)
            bc.addView(hint, hlp)
        }
        bc.setOnClickListener { startActivity(Intent(this, BudgetActivity::class.java)) }
        tap(bc, p.ink)
        val bclp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        bclp.topMargin = dp(this, 10f)
        c.addView(bc, bclp)

        // ---- the rest, honestly marked ----
        val soon = arrayOf(
            arrayOf("الحساب مع الناس", "مين ليّا ومين عليّ"),
            arrayOf("أهداف التوفير", "الهدف اللي بتوفر له"),
            arrayOf("الدهب والزكاة", "الجرامات وسعر النهارده"),
            arrayOf("تقارير الشهر", "فين راحت الفلوس")
        )
        for (x in soon) {
            val r = soonRow(this, p, x[0], "قريباً · " + x[1]) {
                startActivity(Intent(this, SoonActivity::class.java).putExtra("title", x[0]))
            }
            val rlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            rlp.topMargin = dp(this, 8f)
            c.addView(r, rlp)
        }
    }
}
