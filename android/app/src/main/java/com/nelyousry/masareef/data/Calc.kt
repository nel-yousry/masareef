package com.nelyousry.masareef.data

/** حسابات مالية بحتة — مفصولة عشان تتختبر من غير واجهة. */
object Calc {

    fun expense(txs: List<Tx>): Double = txs.filter { it.type == "expense" }.sumOf { it.amount }

    fun income(txs: List<Tx>): Double = txs.filter { it.type == "income" }.sumOf { it.amount }

    fun spentByCat(txs: List<Tx>): Map<String, Double> =
        txs.filter { it.type == "expense" }
            .groupBy { it.catId }
            .mapValues { e -> e.value.sumOf { it.amount } }

    fun walletBalance(wallet: Wallet, allTxs: List<Tx>): Double {
        var bal = wallet.opening
        allTxs.forEach { t ->
            if (t.walletId != wallet.id) return@forEach
            bal += when (t.type) {
                "income", "unsave" -> t.amount
                "expense", "save" -> -t.amount
                else -> 0.0
            }
        }
        return bal
    }

    fun totalBalance(wallets: List<Wallet>, allTxs: List<Tx>): Double =
        wallets.sumOf { walletBalance(it, allTxs) }

    /** إجمالي المصروف لكل شهر من قائمة شهور (لرسم المقارنة). */
    fun monthlyExpenses(allTxs: List<Tx>, months: List<String>): List<Pair<String, Double>> =
        months.map { m -> m to allTxs.filter { it.date.startsWith(m) }.sumOf { if (it.type == "expense") it.amount else 0.0 } }
}
