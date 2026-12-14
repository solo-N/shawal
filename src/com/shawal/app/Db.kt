package com.shawal.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Calendar

class Wallet(val id: Long, val name: String, val kind: String, val balance: Long, val delta: Long)
class Cat(val id: Long, val name: String)
class CatLine(val id: Long, val name: String, val spent: Long, val limit: Long)
class DaySpend(val day: Int, val cents: Long)
class TxRow(val id: Long, val cat: String, val wallet: String, val cents: Long, val day: Int, val month: Int)

class Db(c: Context) : SQLiteOpenHelper(c.applicationContext, "shawal.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE wallets(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, kind TEXT NOT NULL, opening INTEGER NOT NULL DEFAULT 0, sort INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE cats(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, sort INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE txns(id INTEGER PRIMARY KEY AUTOINCREMENT, wallet_id INTEGER NOT NULL, cat_id INTEGER, amount INTEGER NOT NULL, dir INTEGER NOT NULL, note TEXT, ts INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE budgets(month TEXT PRIMARY KEY, total INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE budget_cats(month TEXT NOT NULL, cat_id INTEGER NOT NULL, lim INTEGER NOT NULL, PRIMARY KEY(month, cat_id))")
        db.execSQL("CREATE INDEX tx_ts ON txns(ts)")
        val cats = arrayOf("أكل وشرب", "فواتير", "مواصلات", "بيت", "صحة", "تعليم")
        for (i in cats.indices) {
            val v = ContentValues()
            v.put("name", cats[i]); v.put("sort", i)
            db.insert("cats", null, v)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {}

    private fun monthRange(): Pair<Long, Long> {
        val c = Calendar.getInstance()
        val y = c.get(Calendar.YEAR); val m = c.get(Calendar.MONTH)
        return Pair(monthStart(y, m), monthEnd(y, m))
    }

    fun cats(): List<Cat> {
        val out = ArrayList<Cat>()
        readableDatabase.rawQuery("SELECT id,name FROM cats ORDER BY sort", null).use { r ->
            while (r.moveToNext()) out.add(Cat(r.getLong(0), r.getString(1)))
        }
        return out
    }

    fun wallets(): List<Wallet> {
        val (s, e) = monthRange()
        val out = ArrayList<Wallet>()
        val sql = "SELECT w.id,w.name,w.kind,w.opening" +
                " + IFNULL((SELECT SUM(CASE WHEN dir=1 THEN amount ELSE -amount END) FROM txns t WHERE t.wallet_id=w.id),0) AS bal," +
                " IFNULL((SELECT SUM(CASE WHEN dir=1 THEN amount ELSE -amount END) FROM txns t WHERE t.wallet_id=w.id AND t.ts>=? AND t.ts<?),0) AS dl" +
                " FROM wallets w ORDER BY w.sort,w.id"
        readableDatabase.rawQuery(sql, arrayOf(s.toString(), e.toString())).use { r ->
            while (r.moveToNext()) out.add(Wallet(r.getLong(0), r.getString(1), r.getString(2), r.getLong(3), r.getLong(4)))
        }
        return out
    }

    fun total(): Long = wallets().sumOf { it.balance }

    fun monthInOut(): Pair<Long, Long> {
        val (s, e) = monthRange()
        var inn = 0L; var out = 0L
        readableDatabase.rawQuery(
            "SELECT dir,SUM(amount) FROM txns WHERE ts>=? AND ts<? GROUP BY dir",
            arrayOf(s.toString(), e.toString())
        ).use { r ->
            while (r.moveToNext()) {
                if (r.getInt(0) == 1) inn = r.getLong(1) else out = r.getLong(1)
            }
        }
        return Pair(inn, out)
    }

    fun daysThisMonth(): List<DaySpend> {
        val (s, e) = monthRange()
        val out = ArrayList<DaySpend>()
        readableDatabase.rawQuery(
            "SELECT CAST(strftime('%d', ts/1000, 'unixepoch', 'localtime') AS INTEGER) d, SUM(amount)" +
                    " FROM txns WHERE dir=0 AND ts>=? AND ts<? GROUP BY d ORDER BY d",
            arrayOf(s.toString(), e.toString())
        ).use { r ->
            while (r.moveToNext()) out.add(DaySpend(r.getInt(0), r.getLong(1)))
        }
        return out
    }

    fun daysInMonth(): Int {
        val c = Calendar.getInstance()
        return c.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun today(): Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

    fun spentThisMonth(): Long {
        val (s, e) = monthRange()
        var v = 0L
        readableDatabase.rawQuery("SELECT IFNULL(SUM(amount),0) FROM txns WHERE dir=0 AND ts>=? AND ts<?",
            arrayOf(s.toString(), e.toString())).use { r -> if (r.moveToNext()) v = r.getLong(0) }
        return v
    }

    fun budget(): Long {
        var v = 0L
        readableDatabase.rawQuery("SELECT total FROM budgets WHERE month=?", arrayOf(nowMonthKey())).use { r ->
            if (r.moveToNext()) v = r.getLong(0)
        }
        return v
    }

    fun setBudget(cents: Long) {
        val v = ContentValues()
        v.put("month", nowMonthKey()); v.put("total", cents)
        writableDatabase.insertWithOnConflict("budgets", null, v, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun budgetCats(): List<CatLine> {
        val (s, e) = monthRange()
        val out = ArrayList<CatLine>()
        val sql = "SELECT c.id,c.name,IFNULL((SELECT SUM(t.amount) FROM txns t WHERE t.cat_id=c.id AND t.dir=0 AND t.ts>=? AND t.ts<?),0) sp," +
                " IFNULL((SELECT lim FROM budget_cats b WHERE b.cat_id=c.id AND b.month=?),0) lim" +
                " FROM cats c ORDER BY c.sort"
        val mk = nowMonthKey()
        readableDatabase.rawQuery(sql, arrayOf(s.toString(), e.toString(), mk)).use { r ->
            while (r.moveToNext()) out.add(CatLine(r.getLong(0), r.getString(1), r.getLong(2), r.getLong(3)))
        }
        return out
    }

    fun catLimit(catId: Long): Long {
        var v = 0L
        readableDatabase.rawQuery("SELECT lim FROM budget_cats WHERE month=? AND cat_id=?",
            arrayOf(nowMonthKey(), catId.toString())).use { r -> if (r.moveToNext()) v = r.getLong(0) }
        return v
    }

    fun setCatLimit(catId: Long, cents: Long) {
        val v = ContentValues()
        v.put("month", nowMonthKey()); v.put("cat_id", catId); v.put("lim", cents)
        writableDatabase.insertWithOnConflict("budget_cats", null, v, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun addWallet(name: String, kind: String, opening: Long) {
        val v = ContentValues()
        v.put("name", name); v.put("kind", kind); v.put("opening", opening)
        writableDatabase.insert("wallets", null, v)
    }

    fun addTxn(walletId: Long, catId: Long?, cents: Long, dir: Int, note: String?) {
        val v = ContentValues()
        v.put("wallet_id", walletId); v.put("cat_id", catId); v.put("amount", cents)
        v.put("dir", dir); v.put("note", note); v.put("ts", System.currentTimeMillis())
        writableDatabase.insert("txns", null, v)
    }

    fun catSpent(catId: Long): Long {
        val (s, e) = monthRange()
        var v = 0L
        readableDatabase.rawQuery("SELECT IFNULL(SUM(amount),0) FROM txns WHERE dir=0 AND cat_id=? AND ts>=? AND ts<?",
            arrayOf(catId.toString(), s.toString(), e.toString())).use { r -> if (r.moveToNext()) v = r.getLong(0) }
        return v
    }

    fun txnsThisMonth(): List<TxRow> {
        val (s, e) = monthRange()
        val out = ArrayList<TxRow>()
        val sql = "SELECT t.id, IFNULL(c.name,'من غير قسم'), w.name, t.amount," +
                " CAST(strftime('%d', t.ts/1000, 'unixepoch', 'localtime') AS INTEGER)," +
                " CAST(strftime('%m', t.ts/1000, 'unixepoch', 'localtime') AS INTEGER)" +
                " FROM txns t LEFT JOIN cats c ON c.id=t.cat_id LEFT JOIN wallets w ON w.id=t.wallet_id" +
                " WHERE t.dir=0 AND t.ts>=? AND t.ts<? ORDER BY t.ts DESC"
        readableDatabase.rawQuery(sql, arrayOf(s.toString(), e.toString())).use { r ->
            while (r.moveToNext()) out.add(TxRow(r.getLong(0), r.getString(1), r.getString(2), r.getLong(3), r.getInt(4), r.getInt(5)))
        }
        return out
    }

    fun deleteTxn(id: Long) {
        writableDatabase.delete("txns", "id=?", arrayOf(id.toString()))
    }

    fun txCount(): Long {
        var v = 0L
        readableDatabase.rawQuery("SELECT COUNT(*) FROM txns", null).use { r -> if (r.moveToNext()) v = r.getLong(0) }
        return v
    }
}
