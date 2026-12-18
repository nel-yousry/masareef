package com.nelyousry.masareef

import com.nelyousry.masareef.data.Calc
import com.nelyousry.masareef.data.Tx
import com.nelyousry.masareef.data.Wallet
import org.junit.Assert.assertEquals
import org.junit.Test

class CalcTest {

    private fun tx(id: String, type: String, amount: Double, wallet: String, date: String, cat: String = "c1") =
        Tx(id = id, type = type, amount = amount, catId = cat, walletId = wallet, date = date, createdAt = 1L)

    @Test
    fun walletBalanceFollowsOpeningIncomeAndExpense() {
        val cash = Wallet(id = "w1", name = "كاش", opening = 100.0)
        val txs = listOf(
            tx("1", "expense", 30.0, "w1", "2026-12-01"),
            tx("2", "income", 50.0, "w1", "2026-12-02"),
            tx("3", "expense", 999.0, "w2", "2026-12-03")   // محفظة تانية
        )
        assertEquals(120.0, Calc.walletBalance(cash, txs), 0.001)
    }

    @Test
    fun totalsAndPerCategory() {
        val txs = listOf(
            tx("1", "expense", 100.0, "w1", "2026-12-01", cat = "a"),
            tx("2", "expense", 50.0, "w1", "2026-12-02", cat = "a"),
            tx("3", "expense", 25.0, "w1", "2026-12-03", cat = "b"),
            tx("4", "income", 500.0, "w1", "2026-12-04")
        )
        assertEquals(175.0, Calc.expense(txs), 0.001)
        assertEquals(500.0, Calc.income(txs), 0.001)
        assertEquals(150.0, Calc.spentByCat(txs)["a"]!!, 0.001)
        assertEquals(25.0, Calc.spentByCat(txs)["b"]!!, 0.001)
    }

    @Test
    fun monthlySeriesSplitsByMonth() {
        val txs = listOf(
            tx("1", "expense", 100.0, "w1", "2026-11-10"),
            tx("2", "expense", 40.0, "w1", "2026-12-10"),
            tx("3", "income", 900.0, "w1", "2026-12-11")
        )
        val series = Calc.monthlyExpenses(txs, listOf("2026-11", "2026-12")).toMap()
        assertEquals(100.0, series["2026-11"]!!, 0.001)
        assertEquals(40.0, series["2026-12"]!!, 0.001)   // الدخل مش مصروف
    }

    @Test
    fun totalBalanceSumsWallets() {
        val w = listOf(Wallet(id = "w1", name = "كاش", opening = 100.0), Wallet(id = "w2", name = "فودافون", opening = 0.0))
        val txs = listOf(tx("1", "expense", 30.0, "w1", "2026-12-01"), tx("2", "income", 70.0, "w2", "2026-12-02"))
        assertEquals(140.0, Calc.totalBalance(w, txs), 0.001)
    }
}
