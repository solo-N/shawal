package com.shawal.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

fun atStart(v: View) {
    val l = v.layoutParams
    if (l is LinearLayout.LayoutParams) l.gravity = Gravity.START
}

fun atEnd(v: View) {
    val l = v.layoutParams
    if (l is LinearLayout.LayoutParams) l.gravity = Gravity.END
}

fun statCard(c: android.content.Context, p: Pal, title: String, note: String, value: View, onClick: () -> Unit): View {
    val row = card(c, p)
    row.orientation = LinearLayout.HORIZONTAL
    row.gravity = Gravity.CENTER_VERTICAL
    row.setPadding(dp(c, 14f), dp(c, 12f), dp(c, 6f), dp(c, 12f))
    row.minimumHeight = dp(c, 64f)
    val box = vcol(c)
    box.addView(text(c, title, 16f, p.ink, true))
    if (note.isNotEmpty()) {
        val n = text(c, note, 12f, p.muted)
        val nlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(c, 4f)
        box.addView(n, nlp)
    }
    row.addView(box, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    val vlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    vlp.marginStart = dp(c, 10f)
    row.addView(value, vlp)
    val ch = FrameLayout(c)
    ch.addView(ChevronView(c, p.muted), FrameLayout.LayoutParams(dp(c, 20f), dp(c, 24f), Gravity.CENTER))
    row.addView(ch, lp(dp(c, 40f), dp(c, 48f)))
    row.setOnClickListener { onClick() }
    tap(row, p.ink)
    return row
}

fun figTile(c: android.content.Context, p: Pal, kind: String, title: String, note: String,
            value: View, onClick: () -> Unit): View {
    val box = card(c, p)
    box.setPadding(dp(c, 12f), dp(c, 12f), dp(c, 12f), dp(c, 12f))
    val top = vrow(c)
    val tile = FrameLayout(c)
    tile.background = shape(c, p.trackBg, 11f)
    tile.addView(IconView(c, kind, p.ink), FrameLayout.LayoutParams(dp(c, 19f), dp(c, 19f), Gravity.CENTER))
    top.addView(tile, lp(dp(c, 34f), dp(c, 34f)))
    top.addView(View(c), lp(0, 0, 1f))
    top.addView(text(c, title, 12f, p.muted, true))
    box.addView(top)
    val vlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    vlp.topMargin = dp(c, 9f)
    box.addView(value, vlp)
    atStart(value)
    if (note.isNotEmpty()) {
        val n = text(c, note, 11f, p.muted)
        val nlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(c, 3f)
        box.addView(n, nlp)
        atStart(n)
    }
    box.setOnClickListener { onClick() }
    tap(box, p.ink)
    return box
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
        h.setPadding(dp(this, 16f), dp(this, 14f), dp(this, 12f), dp(this, 12f))
        val hr = vrow(this)
        hr.addView(text(this, "الفلوس اللي معاك في " + wallets.size + " محافظ", 13f, p.onAccent))
        hr.addView(View(this), lp(0, 0, 1f))
        hr.addView(ChevronView(this, p.onAccent), lp(dp(this, 18f), dp(this, 22f)))
        h.addView(hr)
        val hv = moneyPair(this, total, 36f, p.onAccent, p.onAccent)
        h.addView(hv, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).also { it.topMargin = dp(this, 6f) })
        atStart(hv)
        h.setOnClickListener { startActivity(Intent(this, WalletsActivity::class.java)) }
        tap(h, p.onAccent)

        val io = vrow(this)
        val inBlock = vcol(this)
        val inRow = vrow(this)
        inRow.addView(num(this, money(inn), 16f, p.onAccent))
        val inLbl = text(this, "دخل الشهر", 14f, p.onAccent)
        val ilp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        ilp.marginStart = dp(this, 6f)
        inRow.addView(inLbl, ilp)
        inBlock.addView(inRow)
        val outBlock = vcol(this)
        val outRow = vrow(this)
        outRow.addView(num(this, money(out), 16f, p.onAccent))
        val outLbl = text(this, "مصروف الشهر", 14f, p.onAccent)
        val olp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        olp.marginStart = dp(this, 6f)
        outRow.addView(outLbl, olp)
        outBlock.addView(outRow)
        io.addView(inBlock, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        io.addView(outBlock, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        atStart(inBlock)
        atEnd(outBlock)
        val iolp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        iolp.topMargin = dp(this, 14f)
        h.addView(io, iolp)

        val cap = vrow(this)
        cap.addView(text(this, "فاضل " + (dim - today) + " يوم", 12f, p.onAccent))
        cap.addView(View(this), lp(0, 0, 1f))
        cap.addView(
            text(
                this,
                if (today > 0) "بتصرف " + money(Math.round(spent.toDouble() / today)) + " في اليوم" else "",
                12f, p.onAccent
            )
        )
        val clp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        clp.topMargin = dp(this, 14f)
        h.addView(cap, clp)

        c.addView(h, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // ---- the month, on its own card ----
        val chc = card(this, p)
        chc.setPadding(dp(this, 14f), dp(this, 12f), dp(this, 14f), dp(this, 10f))
        val chr = vrow(this)
        chr.addView(text(this, "الشهر يوم بيوم", 16f, p.ink, true))
        chr.addView(View(this), lp(0, 0, 1f))
        chr.addView(text(this, "فاضل " + (dim - today) + " يوم", 12f, p.muted))
        chc.addView(chr)
        val dl = DayLine(this, p, days, dim, today)
        val dllp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 58f))
        dllp.topMargin = dp(this, 6f)
        chc.addView(dl, dllp)
        val chlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        chlp.topMargin = dp(this, 10f)
        c.addView(chc, chlp)

        // ---- budget ----
        val bc = card(this, p)
        bc.setPadding(dp(this, 14f), dp(this, 13f), dp(this, 6f), dp(this, 13f))
        val br = vrow(this)
        br.addView(text(this, "ميزانية الشهر", 16f, p.ink, true))
        br.addView(View(this), lp(0, 0, 1f))
        if (budget > 0) {
            val left = budget - spent
            br.addView(moneyPair(this, Math.max(0, left), 19f, p.ink, p.muted, 12f))
            bc.addView(br)
            val sup = vrow(this)
            sup.addView(text(this, "اتصرف " + money(spent) + " من " + money(budget), 12f, p.muted))
            sup.addView(View(this), lp(0, 0, 1f))
            sup.addView(num(this, pct(spent, budget).toString() + "%", 12f, p.accent))
            val slp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            slp.topMargin = dp(this, 7f)
            bc.addView(sup, slp)
            val tr = TrackView(this, spent.toFloat() / budget, p.accent, p.trackBg)
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
            tlp.topMargin = dp(this, 9f)
            tlp.marginEnd = dp(this, 8f)
            bc.addView(tr, tlp)
        } else {
            br.addView(text(this, "لسه محددتش", 13f, p.muted))
            bc.addView(br)
            val hint = text(this, "اضغط تحدد ميزانية الشهر", 13f, p.accent, true)
            val hlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 6f)
            bc.addView(hint, hlp)
        }
        bc.setOnClickListener { startActivity(Intent(this, BudgetActivity::class.java)) }
        tap(bc, p.ink)
        val bclp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        bclp.topMargin = dp(this, 10f)
        c.addView(bc, bclp)

        // ---- four figures, two by two ----
        val debts = db.debts()
        val owedToMe = debts.filter { it.dir == 1 }.sumOf { it.cents }
        val iOwe = debts.filter { it.dir == 0 }.sumOf { it.cents }
        val net = iOwe - owedToMe
        val debtsTile = figTile(
            this, p, "people", "الحساب مع الناس",
            if (debts.isEmpty()) "مفيش حساب" else "ليّا " + money(owedToMe) + " · عليّ " + money(iOwe),
            if (debts.isEmpty()) text(this, "مفيش", 19f, p.muted)
            else moneyPair(this, Math.abs(net), 19f, if (net > 0) p.bad else p.ink, p.muted, 12f)
        ) { startActivity(Intent(this, DebtsActivity::class.java)) }

        val goals = db.goals()
        val openGoals = goals.filter { it.target > 0 && it.saved < it.target }
        val near = openGoals.maxByOrNull { it.saved.toDouble() / it.target }
        val goalsTile = figTile(
            this, p, "target",
            if (near != null) "أقرب هدف: " + near.name else "أهداف التوفير",
            if (near != null) money(near.saved) + " من " + money(near.target)
            else if (goals.isEmpty()) "لسه مفيش هدف" else "كل الأهداف خلصت",
            if (near != null) num(this, pct(near.saved, near.target).toString() + "%", 19f, p.accent)
            else text(this, "لسه", 19f, p.muted)
        ) { startActivity(Intent(this, GoalsActivity::class.java)) }

        val goldTotal = db.goldTotal()
        val grams = db.goldRows().sumOf { it.grams }
        val goldTile = figTile(
            this, p, "coin", "الدهب والزكاة",
            if (grams > 0) String.format(java.util.Locale.US, "%.2f", grams) + " جرام" else "لسه مفيش جرامات",
            moneyPair(this, goldTotal, 19f, p.special, p.muted, 12f)
        ) { startActivity(Intent(this, GoldActivity::class.java)) }

        val last = db.spentLastMonth()
        val repTile = figTile(
            this, p, "chart", "تقارير الشهر",
            if (last > 0) (if (spent < last) "أقل من الشهر اللي فات بـ " else "أكتر من الشهر اللي فات بـ ") + money(Math.abs(last - spent))
            else "فين راحت الفلوس",
            moneyPair(this, spent, 19f, p.ink, p.muted, 12f)
        ) { startActivity(Intent(this, ReportsActivity::class.java)) }

        val row1 = vrow(this)
        row1.addView(debtsTile, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).also { it.marginEnd = dp(this, 5f) })
        row1.addView(goalsTile, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).also { it.marginStart = dp(this, 5f) })
        val r1lp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        r1lp.topMargin = dp(this, 10f)
        c.addView(row1, r1lp)

        val row2 = vrow(this)
        row2.addView(goldTile, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).also { it.marginEnd = dp(this, 5f) })
        row2.addView(repTile, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).also { it.marginStart = dp(this, 5f) })
        val r2lp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        r2lp.topMargin = dp(this, 10f)
        c.addView(row2, r2lp)
    }
}
