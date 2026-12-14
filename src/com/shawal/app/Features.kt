package com.shawal.app

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

fun gramsText(g: Double): String = String.format(Locale.US, "%.2f", g)

fun chipsRow(c: android.content.Context, p: Pal, labels: Array<String>, selected: Int, onPick: (Int) -> Unit): LinearLayout {
    val row = vrow(c)
    val chips = ArrayList<TextView>()
    for (i in labels.indices) {
        val ch = text(c, labels[i], 13f, if (i == selected) p.accent else p.muted, true)
        ch.gravity = Gravity.CENTER
        ch.setPadding(dp(c, 6f), dp(c, 12f), dp(c, 6f), dp(c, 12f))
        ch.background = if (i == selected) shape(c, p.surface, 12f, p.accent, 1.5f) else shape(c, p.surface, 12f, p.border, 1f)
        val chlp = lp(0, dp(c, 46f), 1f)
        chlp.marginStart = dp(c, 6f)
        chlp.topMargin = dp(c, 8f)
        ch.setOnClickListener {
            onPick(i)
            for (x in chips) {
                x.setTextColor(p.muted)
                x.background = shape(c, p.surface, 12f, p.border, 1f)
            }
            ch.setTextColor(p.accent)
            ch.background = shape(c, p.surface, 12f, p.accent, 1.5f)
        }
        chips.add(ch)
        row.addView(ch, chlp)
    }
    return row
}

fun simpleRow(c: android.content.Context, p: Pal, title: String, note: String, value: View, onClick: () -> Unit): View {
    val row = vcol(c)
    row.setPadding(dp(c, 14f), dp(c, 12f), dp(c, 14f), dp(c, 12f))
    val top = vrow(c)
    top.addView(text(c, title, 16f, p.ink, true))
    top.addView(View(c), lp(0, 0, 1f))
    top.addView(value)
    row.addView(top)
    if (note.isNotEmpty()) {
        val n = text(c, note, 12f, p.muted)
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(c, 4f)
        row.addView(n, nlp)
    }
    row.setOnClickListener { onClick() }
    tap(row, p.ink)
    return row
}

fun divider(c: android.content.Context, p: Pal): View {
    val v = View(c)
    v.setBackgroundColor(p.border)
    v.layoutParams = lp(ViewGroup.LayoutParams.MATCH_PARENT, 1)
    return v
}

// ======================= debts =======================
class DebtsActivity : Activity() {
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
        val s = buildScreen(this, true, "")
        val p = s.p
        val c = s.content
        val db = s.db
        val debts = db.debts()
        val mine = debts.filter { it.dir == 1 }
        val theirs = debts.filter { it.dir == 0 }
        val owedToMe = mine.sumOf { it.cents }
        val iOwe = theirs.sumOf { it.cents }
        val net = iOwe - owedToMe

        val h = heroCard(this, p)
        h.setPadding(dp(this, 16f), dp(this, 14f), dp(this, 16f), dp(this, 14f))
        h.addView(text(this, if (net > 0) "الصافي عليك" else if (net < 0) "الصافي ليك" else "الحساب متساوي", 13f, p.onAccent))
        val hv = moneyPair(this, Math.abs(net), 34f, p.onAccent, p.onAccent)
        val hvlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        hvlp.topMargin = dp(this, 6f)
        h.addView(hv, hvlp)
        atStart(hv)
        val lr = vrow(this)
        lr.addView(text(this, "ليّا " + money(owedToMe), 14f, p.onAccent))
        lr.addView(View(this), lp(0, 0, 1f))
        lr.addView(text(this, "عليّ " + money(iOwe), 14f, p.onAccent))
        val lrlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lrlp.topMargin = dp(this, 12f)
        h.addView(lr, lrlp)
        c.addView(h, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        if (debts.isEmpty()) {
            val box = card(this, p)
            box.setPadding(dp(this, 16f), dp(this, 16f), dp(this, 16f), dp(this, 16f))
            box.addView(text(this, "مفيش ديون مسجلة", 16f, p.ink, true))
            val t = text(this, "سجل اللي ليك واللي عليك، وشوال يحسب الصافي لوحده.", 12f, p.muted)
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            tlp.topMargin = dp(this, 8f)
            box.addView(t, tlp)
            val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            blp.topMargin = dp(this, 10f)
            c.addView(box, blp)
        }

        if (mine.isNotEmpty()) {
            c.addView(sectionLabel(this, p, "الناس اللي ليّا"))
            val box = card(this, p)
            for (i in mine.indices) {
                val d = mine[i]
                box.addView(simpleRow(this, p, d.person, d.note, moneyPair(this, d.cents, 18f, p.good, p.muted, 11f)) { askSettle(d) })
                if (i < mine.size - 1) box.addView(divider(this, p))
            }
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        if (theirs.isNotEmpty()) {
            c.addView(sectionLabel(this, p, "الناس اللي عليّ"))
            val box = card(this, p)
            for (i in theirs.indices) {
                val d = theirs[i]
                box.addView(simpleRow(this, p, d.person, d.note, moneyPair(this, d.cents, 18f, p.bad, p.muted, 11f)) { askSettle(d) })
                if (i < theirs.size - 1) box.addView(divider(this, p))
            }
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        val add = pill(this, p, "سجل دين جديد", true) { askNew() }
        val alp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        alp.topMargin = dp(this, 14f)
        c.addView(add, alp)
        val note = text(this, "اضغط على أي اسم عشان تسجله خلص", 12f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        c.addView(note, nlp)
    }

    private fun askSettle(d: Debt) {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        box.addView(text(this, d.person + " · " + money(d.cents), 16f, p.ink, true))
        val t = text(this, "لو استلمت أو سددت، علمه خلص وهيطلع من الحساب.", 12f, p.muted)
        val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        tlp.topMargin = dp(this, 8f)
        box.addView(t, tlp)
        showDialog(this, "تسجيل إنه خلص", box, "خلص") { Db(this).settleDebt(d.id); draw() }
    }

    private fun askNew() {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        val person = inputBox(this, p, "اسم الشخص", false)
        box.addView(person, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f)))
        val amount = inputBox(this, p, "المبلغ", true)
        val alp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        alp.topMargin = dp(this, 8f)
        box.addView(amount, alp)
        val note = inputBox(this, p, "على إيه (اختياري)", false)
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        nlp.topMargin = dp(this, 8f)
        box.addView(note, nlp)
        var dir = 1
        box.addView(text(this, "مين اللي عليه؟", 12f, p.muted))
        box.addView(chipsRow(this, p, arrayOf("هو عليّ", "أنا عليّ"), 0) { dir = if (it == 0) 1 else 0 })
        showDialog(this, "دين جديد", box, "أضف") {
            val n = person.text.toString().trim()
            val cents = parseMoney(amount.text.toString())
            if (n.isNotEmpty() && cents > 0) {
                Db(this).addDebt(n, cents, dir, note.text.toString().trim())
                draw()
            }
        }
    }
}

// ======================= goals =======================
class GoalsActivity : Activity() {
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
        val s = buildScreen(this, true, "")
        val p = s.p
        val c = s.content
        val db = s.db
        val goals = db.goals()
        val saved = goals.sumOf { it.saved }
        val target = goals.sumOf { it.target }

        val h = heroCard(this, p)
        h.setPadding(dp(this, 16f), dp(this, 14f), dp(this, 16f), dp(this, 14f))
        h.addView(text(this, "محوّش في الأهداف", 13f, p.onAccent))
        val hv = moneyPair(this, saved, 34f, p.onAccent, p.onAccent)
        val hvlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        hvlp.topMargin = dp(this, 6f)
        h.addView(hv, hvlp)
        atStart(hv)
        h.addView(text(this, "من " + money(target) + " انت عايز توصلهم", 14f, p.onAccent))
        if (target > 0) {
            val tr = TrackView(this, saved.toFloat() / target, p.onAccent, mix(p.onAccent, p.accent, 0.72f))
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
            tlp.topMargin = dp(this, 12f)
            h.addView(tr, tlp)
        }
        c.addView(h, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        if (goals.isEmpty()) {
            val box = card(this, p)
            box.setPadding(dp(this, 16f), dp(this, 16f), dp(this, 16f), dp(this, 16f))
            box.addView(text(this, "مفيش أهداف لسه", 16f, p.ink, true))
            val t = text(this, "حدد هدف: مبلغ ومدة، وشوال يقولك فاضل كام في الشهر.", 12f, p.muted)
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            tlp.topMargin = dp(this, 8f)
            box.addView(t, tlp)
            val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            blp.topMargin = dp(this, 10f)
            c.addView(box, blp)
        } else {
            c.addView(sectionLabel(this, p, "الأهداف"))
            val box = card(this, p)
            for (i in goals.indices) {
                val g = goals[i]
                val ratio = if (g.target > 0) g.saved.toFloat() / g.target else 0f
                val left = Math.max(0, g.target - g.saved)
                val months = if (g.monthly > 0) Math.ceil(left.toDouble() / g.monthly).toInt() else 0
                val row = vcol(this)
                row.setPadding(dp(this, 14f), dp(this, 13f), dp(this, 14f), dp(this, 13f))
                val top = vrow(this)
                top.addView(text(this, g.name, 16f, p.ink, true))
                top.addView(View(this), lp(0, 0, 1f))
                top.addView(num(this, pct(g.saved, g.target).toString() + "%", 14f, if (ratio >= 1f) p.good else p.accent))
                row.addView(top)
                val sub = vrow(this)
                sub.addView(text(this, money(g.saved) + " من " + money(g.target), 12f, p.muted))
                sub.addView(View(this), lp(0, 0, 1f))
                if (left > 0) sub.addView(text(this, "فاضل " + money(left) + (if (months > 0) " · " + months + " شهر" else ""), 12f, p.muted))
                else sub.addView(text(this, "خلص", 12f, p.good, true))
                val slp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                slp.topMargin = dp(this, 6f)
                row.addView(sub, slp)
                val tr = TrackView(this, ratio, if (ratio >= 1f) p.good else p.accent, p.trackBg)
                val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
                tlp.topMargin = dp(this, 9f)
                row.addView(tr, tlp)
                row.setOnClickListener { askAdd(g) }
                tap(row, p.ink)
                box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                if (i < goals.size - 1) box.addView(divider(this, p))
            }
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        val add = pill(this, p, "هدف جديد", true) { askNew() }
        val alp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        alp.topMargin = dp(this, 14f)
        c.addView(add, alp)
        val note = text(this, "اضغط على أي هدف تزوده بفلوس", 12f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        c.addView(note, nlp)
    }

    private fun askAdd(g: Goal) {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        box.addView(text(this, g.name + " · محوّش " + money(g.saved) + " من " + money(g.target), 14f, p.muted))
        val amount = inputBox(this, p, "زوّد كام", true)
        val alp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        alp.topMargin = dp(this, 10f)
        box.addView(amount, alp)
        showDialog(this, "زوّد توفير", box, "زوّد") {
            val cents = parseMoney(amount.text.toString())
            if (cents > 0) {
                Db(this).addToGoal(g.id, cents)
                draw()
            }
        }
    }

    private fun askNew() {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        val name = inputBox(this, p, "اسم الهدف", false)
        box.addView(name, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f)))
        val target = inputBox(this, p, "المبلغ اللي عايزه", true)
        val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        tlp.topMargin = dp(this, 8f)
        box.addView(target, tlp)
        val monthly = inputBox(this, p, "بتوفر كام في الشهر", true)
        val mlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        mlp.topMargin = dp(this, 8f)
        box.addView(monthly, mlp)
        showDialog(this, "هدف جديد", box, "أضف") {
            val n = name.text.toString().trim()
            val t = parseMoney(target.text.toString())
            if (n.isNotEmpty() && t > 0) {
                Db(this).addGoal(n, t, parseMoney(monthly.text.toString()))
                draw()
            }
        }
    }
}

// ======================= gold =======================
class GoldActivity : Activity() {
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
        val s = buildScreen(this, true, "")
        val p = s.p
        val c = s.content
        val db = s.db
        val rows = db.goldRows()
        val price = db.goldPrice()
        val total = db.goldTotal()
        val grams = rows.sumOf { it.grams }
        val pure = rows.sumOf { it.grams * it.karat / 24.0 }

        val h = heroCard(this, p)
        h.setPadding(dp(this, 16f), dp(this, 14f), dp(this, 16f), dp(this, 14f))
        h.addView(text(this, "قيمة الدهب", 13f, p.onAccent))
        val hv = moneyPair(this, total, 34f, p.special, p.special)
        val hvlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        hvlp.topMargin = dp(this, 6f)
        h.addView(hv, hvlp)
        atStart(hv)
        h.addView(text(this, gramsText(grams) + " جرام في " + rows.size + " سطر", 14f, p.onAccent))
        c.addView(h, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        if (rows.isNotEmpty()) {
            c.addView(sectionLabel(this, p, "الجرامات"))
            val box = card(this, p)
            for (i in rows.indices) {
                val g = rows[i]
                val value = if (price > 0) Math.round(g.grams * price * (g.karat / 21.0)) else 0
                box.addView(
                    simpleRow(this, p, gramsText(g.grams) + " جرام عيار " + g.karat, "بالسعر اللي انت كاتبه",
                        moneyPair(this, value, 18f, p.special, p.muted, 11f)) { askDelete(g) })
                if (i < rows.size - 1) box.addView(divider(this, p))
            }
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }

        c.addView(sectionLabel(this, p, "سعر الجرام"))
        val pc = card(this, p)
        pc.setPadding(dp(this, 14f), dp(this, 13f), dp(this, 14f), dp(this, 13f))
        val pr = vrow(this)
        pr.addView(text(this, "عيار 21", 16f, p.ink, true))
        pr.addView(View(this), lp(0, 0, 1f))
        pr.addView(moneyPair(this, price, 19f, p.ink, p.muted, 12f))
        pc.addView(pr)
        val pn = text(this, "بتعدله وقت ما السعر يتغير", 12f, p.muted)
        val pnlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        pnlp.topMargin = dp(this, 5f)
        pc.addView(pn, pnlp)
        pc.setOnClickListener { askPrice() }
        tap(pc, p.ink)
        c.addView(pc, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        // nisab and zakat
        val nisab = 85.0
        val reached = pure >= nisab
        val zakat = Math.round(total * 0.025)
        val zc = card(this, p)
        zc.setPadding(dp(this, 14f), dp(this, 14f), dp(this, 14f), dp(this, 14f))
        zc.addView(text(this, "زكاة الدهب 2.5 في المية", 16f, p.ink, true))
        val zv = moneyPair(this, zakat, 22f, p.special, p.muted, 12f)
        val zvlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        zvlp.topMargin = dp(this, 6f)
        zc.addView(zv, zvlp)
        atStart(zv)
        val zn = text(
            this,
            (if (reached) "وصلت للنصاب" else "لسه ما وصلتش للنصاب") +
                    " · عندك " + gramsText(pure) + " جرام خالص، والحد 85 جرام. بتتحسب عليها الحول، يعني مرة كل سنة قمرية.",
            12f, p.muted
        )
        val znlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        znlp.topMargin = dp(this, 8f)
        zc.addView(zn, znlp)
        val zc2 = text(this, "وانت اللي تطلعها، التطبيق بيحسبها بس ومش بيخصمها من فلوسك.", 12f, p.muted)
        val zc2lp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        zc2lp.topMargin = dp(this, 6f)
        zc.addView(zc2, zc2lp)
        val zclp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        zclp.topMargin = dp(this, 10f)
        c.addView(zc, zclp)

        val add = pill(this, p, "أضف جرامات", true) { askAdd() }
        val alp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        alp.topMargin = dp(this, 14f)
        c.addView(add, alp)
    }

    private fun askAdd() {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        var karat = 21
        box.addView(text(this, "العيار", 12f, p.muted))
        box.addView(chipsRow(this, p, arrayOf("عيار 24", "عيار 21", "عيار 18"), 1) { karat = when (it) { 0 -> 24; 2 -> 18; else -> 21 } })
        val grams = inputBox(this, p, "كام جرام", true)
        val glp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        glp.topMargin = dp(this, 10f)
        box.addView(grams, glp)
        showDialog(this, "أضف دهب", box, "أضف") {
            val g = grams.text.toString().trim().replace(",", ".").toDoubleOrNull() ?: 0.0
            if (g > 0) {
                Db(this).addGold(karat, g)
                draw()
            }
        }
    }

    private fun askPrice() {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        box.addView(text(this, "سعر الجرام عيار 21 النهارده", 12f, p.muted))
        val e = inputBox(this, p, "السعر", true)
        val cur = Db(this).goldPrice()
        if (cur > 0) e.setText(money(cur).replace(",", ""))
        val elp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        elp.topMargin = dp(this, 10f)
        box.addView(e, elp)
        showDialog(this, "سعر الجرام", box, "احفظ") {
            val v = parseMoney(e.text.toString())
            if (v > 0) {
                Db(this).setGoldPrice(v)
                draw()
            }
        }
    }

    private fun askDelete(g: GoldRow) {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        box.addView(text(this, gramsText(g.grams) + " جرام عيار " + g.karat, 16f, p.ink, true))
        box.addView(text(this, "تشيله من الحساب؟", 12f, p.muted))
        showDialog(this, "شيل دهب", box, "شيل") { Db(this).deleteGold(g.id); draw() }
    }
}

// ======================= reports =======================
class ReportsActivity : Activity() {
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
        val s = buildScreen(this, true, "التقارير")
        val p = s.p
        val c = s.content
        val db = s.db
        val spent = db.spentThisMonth()
        val last = db.spentLastMonth()
        val cats = db.budgetCats().filter { it.spent > 0 }.sortedByDescending { it.spent }
        val days = db.daysThisMonth().associate { it.day to it.cents }
        val today = db.today()

        val h = heroCard(this, p)
        h.setPadding(dp(this, 16f), dp(this, 14f), dp(this, 16f), dp(this, 12f))
        h.addView(text(this, "مصروف " + monthTitle(), 13f, p.onAccent))
        val hv = moneyPair(this, spent, 34f, p.onAccent, p.onAccent)
        val hvlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        hvlp.topMargin = dp(this, 6f)
        h.addView(hv, hvlp)
        atStart(hv)
        val cap = vrow(this)
        cap.addView(text(this, if (today > 0) "متوسط اليوم " + money(Math.round(spent.toDouble() / today)) else "", 12f, p.onAccent))
        cap.addView(View(this), lp(0, 0, 1f))
        if (last > 0) cap.addView(
            text(this, (if (spent < last) "أقل من الشهر اللي فات بـ " else "أكتر بـ ") + money(Math.abs(last - spent)), 12f, p.onAccent)
        )
        val caplp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        caplp.topMargin = dp(this, 12f)
        h.addView(cap, caplp)
        val dl = DayLine(this, p, days, db.daysInMonth(), today)
        val dllp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 58f))
        dllp.topMargin = dp(this, 6f)
        h.addView(dl, dllp)
        c.addView(h, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        if (cats.isEmpty()) {
            val box = card(this, p)
            box.setPadding(dp(this, 16f), dp(this, 16f), dp(this, 16f), dp(this, 16f))
            box.addView(text(this, "مفيش مصاريف الشهر ده", 16f, p.ink, true))
            val t = text(this, "أول ما تسجل مصروف، هنا بتشوف فلوسك راحت فين.", 12f, p.muted)
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            tlp.topMargin = dp(this, 8f)
            box.addView(t, tlp)
            val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            blp.topMargin = dp(this, 10f)
            c.addView(box, blp)
            return
        }

        c.addView(sectionLabel(this, p, "راحت فين"))
        val box = card(this, p)
        for (i in cats.indices) {
            val cl = cats[i]
            val share = if (spent > 0) cl.spent.toFloat() / spent else 0f
            val row = vcol(this)
            row.setPadding(dp(this, 14f), dp(this, 12f), dp(this, 14f), dp(this, 12f))
            val top = vrow(this)
            top.addView(text(this, cl.name, 16f, p.ink, true))
            top.addView(View(this), lp(0, 0, 1f))
            top.addView(num(this, pct(cl.spent, spent).toString() + "%", 14f, if (i == 0) p.special else p.muted))
            row.addView(top)
            val sub = vrow(this)
            sub.addView(text(this, money(cl.spent), 12f, p.muted))
            row.addView(sub)
            val tr = TrackView(this, share, if (i == 0) p.special else p.accent, p.trackBg)
            val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
            tlp.topMargin = dp(this, 8f)
            row.addView(tr, tlp)
            box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (i < cats.size - 1) box.addView(divider(this, p))
        }
        c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
}
