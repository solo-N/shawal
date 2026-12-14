package com.shawal.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class AddActivity : Activity() {
    private var catId: Long = -1
    private var walletId: Long = -1
    private var stateView: TextView? = null
    private var dbRef: Db? = null

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        Theme.apply(this)
        draw()
    }

    private fun draw() {
        val s = buildScreen(this, true, "")
        val p = s.p
        val c = s.content
        val db = s.db
        dbRef = db
        val cats = db.cats()
        val wallets = db.wallets()
        if (wallets.isNotEmpty()) walletId = wallets[0].id

        val amt = card(this, p)
        amt.setPadding(dp(this, 14f), dp(this, 13f), dp(this, 14f), dp(this, 13f))
        amt.addView(text(this, "المبلغ", 13f, p.muted))
        val row = vrow(this)
        val e = EditText(this)
        e.hint = "0.00"
        e.setTextSize(32f)
        e.setTextColor(p.ink)
        e.setHintTextColor(p.muted)
        e.background = null
        e.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        e.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        e.fontFeatureSettings = "tnum"
        e.gravity = Gravity.START or Gravity.CENTER_VERTICAL
        e.layoutDirection = View.LAYOUT_DIRECTION_RTL
        row.addView(e, lp(0, dp(this, 56f), 1f))
        row.addView(text(this, "ج.م", 15f, p.muted, true))
        val rlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        rlp.topMargin = dp(this, 2f)
        amt.addView(row, rlp)
        val state = text(this, "", 12f, p.bad, true)
        val stlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        stlp.topMargin = dp(this, 4f)
        amt.addView(state, stlp)
        stateView = state
        c.addView(amt, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        c.addView(sectionLabel(this, p, "على إيه؟"))
        val names = Array(cats.size) { cats[it].name }
        var pick = -1
        val catRows = vcol(this)
        var line = vrow(this)
        for (i in cats.indices) {
            val ch = text(this, cats[i].name, 13f, p.muted, true)
            ch.gravity = Gravity.CENTER
            ch.setPadding(dp(this, 4f), dp(this, 13f), dp(this, 4f), dp(this, 13f))
            ch.background = shape(this, p.surface, 12f, p.border, 1f)
            ch.setOnClickListener {
                pick = i
                catId = cats[i].id
                for (k in 0 until catRows.childCount) {
                    val l = catRows.getChildAt(k) as LinearLayout
                    for (j in 0 until l.childCount) {
                        val x = l.getChildAt(j) as TextView
                        x.setTextColor(p.muted)
                        x.background = shape(this, p.surface, 12f, p.border, 1f)
                    }
                }
                ch.setTextColor(p.accent)
                ch.background = shape(this, p.surface, 12f, p.accent, 1.5f)
                updateState(e.text.toString())
            }
            val chlp = lp(0, dp(this, 48f), 1f)
            chlp.marginStart = dp(this, 6f)
            chlp.topMargin = dp(this, 8f)
            line.addView(ch, chlp)
            if (i % 3 == 2 || i == cats.size - 1) {
                catRows.addView(line, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                line = vrow(this)
            }
        }
        c.addView(catRows, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        c.addView(sectionLabel(this, p, "من محفظة"))
        if (wallets.isEmpty()) {
            val w = card(this, p)
            w.setPadding(dp(this, 14f), dp(this, 14f), dp(this, 14f), dp(this, 14f))
            w.addView(text(this, "لازم محفظة الأول", 16f, p.ink, true))
            val h = text(this, "من غير محفظة مفيش حاجة تتخصم منها.", 12f, p.muted)
            val hlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 6f)
            w.addView(h, hlp)
            val go = pill(this, p, "افتح المحافظ", false) {
                startActivity(Intent(this, WalletsActivity::class.java))
                finish()
            }
            val glp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            glp.topMargin = dp(this, 10f)
            w.addView(go, glp)
            c.addView(w, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        } else {
            val wnames = Array(wallets.size) { wallets[it].name }
            c.addView(chipsRow(this, p, wnames, 0) { walletId = wallets[it].id })
        }

        val save = pill(this, p, "سجل المصروف", true) {
            val cents = parseMoney(e.text.toString())
            if (cents <= 0) {
                Toast.makeText(this, "اكتب المبلغ", Toast.LENGTH_SHORT).show()
            } else if (walletId <= 0) {
                Toast.makeText(this, "اختار محفظة", Toast.LENGTH_SHORT).show()
            } else {
                db.addTxn(walletId, if (catId > 0) catId else null, cents, 0, null)
                Toast.makeText(this, "اتسجل", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        val slp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        slp.topMargin = dp(this, 18f)
        c.addView(save, slp)

        e.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, cc: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, cc: Int) { updateState(s?.toString() ?: "") }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun updateState(amountText: String) {
        val st = stateView ?: return
        val cents = parseMoney(amountText)
        if (catId <= 0 || cents <= 0) {
            st.text = ""
            return
        }
        val db = dbRef ?: return
        val lim = db.catLimit(catId)
        if (lim <= 0) {
            st.text = ""
            return
        }
        val spent = db.catSpent(catId)
        val after = spent + cents
        if (after * 10 >= lim * 8) {
            st.setTextColor(Theme.of(this).bad)
            st.text = "هيعدي حد الـ 80 في المية · " + money(after) + " من " + money(lim)
        } else {
            st.setTextColor(Theme.of(this).muted)
            st.text = "هيبقى " + money(after) + " من " + money(lim)
        }
    }
}

class BudgetActivity : Activity() {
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
        val budget = db.budget()
        val spent = db.spentThisMonth()
        val cats = db.budgetCats()

        if (budget <= 0) {
            val box = card(this, p)
            box.setPadding(dp(this, 16f), dp(this, 18f), dp(this, 16f), dp(this, 18f))
            box.addView(text(this, "لسه محددتش ميزانية الشهر", 17f, p.ink, true))
            val h = text(this, "حدد رقم واحد للشهر، وشوال يقولك فاضل منه كام كل ما تصرف.", 12f, p.muted)
            val hlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 8f)
            box.addView(h, hlp)
            val go = pill(this, p, "حدد ميزانية الشهر", true) { askTotal() }
            val glp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            glp.topMargin = dp(this, 14f)
            box.addView(go, glp)
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            return
        }

        val left = Math.max(0, budget - spent)
        c.addView(text(this, "فاضل من ميزانية الشهر", 13f, p.muted))
        val mv = moneyPair(this, left, 36f, p.ink, p.muted, 14f)
        val mlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        mlp.topMargin = dp(this, 6f)
        c.addView(mv, mlp)
        atStart(mv)
        val sup = vrow(this)
        sup.addView(text(this, "اتصرف " + money(spent) + " من " + money(budget), 13f, p.muted))
        sup.addView(View(this), lp(0, 0, 1f))
        sup.addView(num(this, pct(spent, budget).toString() + "%", 13f, p.accent))
        val slp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        slp.topMargin = dp(this, 8f)
        c.addView(sup, slp)
        val tr = TrackView(this, spent.toFloat() / budget, p.accent, p.trackBg)
        val tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
        tlp.topMargin = dp(this, 9f)
        c.addView(tr, tlp)

        val worst = cats.filter { it.limit > 0 && it.spent * 10 >= it.limit * 8 }.maxByOrNull { it.spent.toDouble() / it.limit }
        if (worst != null) {
            val w = vcol(this)
            w.background = shape(this, p.surface, 12f, p.bad, 1.2f)
            w.setPadding(dp(this, 14f), dp(this, 13f), dp(this, 14f), dp(this, 13f))
            w.addView(text(this, worst.name + " عدّت حد الـ 80 في المية", 15f, p.bad, true))
            val l = text(this, "فاضل " + money(Math.max(0, worst.limit - worst.spent)) + " بس من " + money(worst.limit), 12f, p.bad)
            val llp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            llp.topMargin = dp(this, 4f)
            w.addView(l, llp)
            val wlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            wlp.topMargin = dp(this, 12f)
            c.addView(w, wlp)
        }

        c.addView(sectionLabel(this, p, "حدود الأقسام"))
        val box = card(this, p)
        for (i in cats.indices) {
            val cl = cats[i]
            val over = cl.limit > 0 && cl.spent * 10 >= cl.limit * 8
            val row = vcol(this)
            row.setPadding(dp(this, 14f), dp(this, 12f), dp(this, 14f), dp(this, 12f))
            val top = vrow(this)
            top.addView(text(this, cl.name, 16f, p.ink, true))
            top.addView(View(this), lp(0, 0, 1f))
            top.addView(num(this, if (cl.limit > 0) pct(cl.spent, cl.limit).toString() + "%" else "—", 13f, if (over) p.bad else p.accent))
            row.addView(top)
            val bot = text(this, money(cl.spent) + (if (cl.limit > 0) " من " + money(cl.limit) else " · من غير حد"), 12f, p.muted)
            val blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            blp.topMargin = dp(this, 5f)
            row.addView(bot, blp)
            if (cl.limit > 0) {
                val t = TrackView(this, cl.spent.toFloat() / cl.limit, if (over) p.bad else p.accent, p.trackBg)
                val tp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 10f))
                tp.topMargin = dp(this, 8f)
                row.addView(t, tp)
            }
            row.setOnClickListener { askLimit(cl) }
            tap(row, p.ink)
            box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (i < cats.size - 1) box.addView(divider(this, p))
        }
        c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val edit = pill(this, p, "عدل ميزانية الشهر", false) { askTotal() }
        val elp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        elp.topMargin = dp(this, 14f)
        c.addView(edit, elp)
        val note = text(this, "اضغط على أي قسم تحددله حد", 12f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 10f)
        c.addView(note, nlp)
    }

    private fun askTotal() {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        box.addView(text(this, "ميزانية الشهر كلها", 12f, p.muted))
        val e = inputBox(this, p, "المبلغ", true)
        val cur = Db(this).budget()
        if (cur > 0) e.setText(money(cur).replace(",", ""))
        val elp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        elp.topMargin = dp(this, 10f)
        box.addView(e, elp)
        showDialog(this, "ميزانية الشهر", box, "احفظ") {
            Db(this).setBudget(parseMoney(e.text.toString()))
            draw()
        }
    }

    private fun askLimit(cl: CatLine) {
        val p = Theme.of(this)
        val box = dialogBox(this, p)
        box.addView(text(this, "حد " + cl.name + " في الشهر", 12f, p.muted))
        val e = inputBox(this, p, "المبلغ", true)
        if (cl.limit > 0) e.setText(money(cl.limit).replace(",", ""))
        val elp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(this, 52f))
        elp.topMargin = dp(this, 10f)
        box.addView(e, elp)
        showDialog(this, "حد " + cl.name, box, "احفظ") {
            Db(this).setCatLimit(cl.id, parseMoney(e.text.toString()))
            draw()
        }
    }
}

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
            box.setPadding(dp(this, 16f), dp(this, 16f), dp(this, 16f), dp(this, 16f))
            box.addView(text(this, "مفيش حركات الشهر ده", 16f, p.ink, true))
            val h = text(this, "أول ما تسجل مصروف هيبان هنا، وتقدر تشيله لو غلطت.", 12f, p.muted)
            val hlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            hlp.topMargin = dp(this, 8f)
            box.addView(h, hlp)
            c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            return
        }

        val box = card(this, p)
        for (i in rows.indices) {
            val t = rows[i]
            val row = vrow(this)
            row.setPadding(dp(this, 14f), dp(this, 12f), dp(this, 6f), dp(this, 12f))
            row.minimumHeight = dp(this, 60f)
            val box2 = vcol(this)
            box2.addView(text(this, t.cat, 16f, p.ink, true))
            val sub = text(this, t.wallet + " · " + t.day + "/" + t.month, 12f, p.muted)
            val slp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            slp.topMargin = dp(this, 4f)
            box2.addView(sub, slp)
            row.addView(box2, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(moneyPair(this, t.cents, 17f, p.bad, p.muted, 11f))
            val del = text(this, "حذف", 12f, p.bad, true)
            del.gravity = Gravity.CENTER
            del.minWidth = dp(this, 48f)
            val dlp = lp(dp(this, 52f), dp(this, 48f))
            dlp.marginStart = dp(this, 8f)
            del.setOnClickListener {
                db.deleteTxn(t.id)
                Toast.makeText(this, "اتشال", Toast.LENGTH_SHORT).show()
                draw()
            }
            row.addView(del, dlp)
            box.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            if (i < rows.size - 1) box.addView(divider(this, p))
        }
        c.addView(box, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        val note = text(this, "اضغط حذف على أي حركة غلط تشيلها", 12f, p.muted)
        note.gravity = Gravity.CENTER
        val nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        nlp.topMargin = dp(this, 12f)
        c.addView(note, nlp)
    }
}
