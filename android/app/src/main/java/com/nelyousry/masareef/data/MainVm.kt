package com.nelyousry.masareef.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainVm(app: Application) : AndroidViewModel(app) {

    private val dao = AppDb.get(app).dao()
    private val appCtx = app.applicationContext

    val month = MutableStateFlow(Fmt.month())

    val cats: StateFlow<List<Cat>> =
        dao.cats().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val wallets: StateFlow<List<Wallet>> =
        dao.wallets().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val goals: StateFlow<List<Goal>> =
        dao.goals().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allTxs: StateFlow<List<Tx>> =
        dao.allTxs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthTxs: StateFlow<List<Tx>> = month
        .flatMapLatest { dao.monthTxs(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun prevMonth() {
        month.value = java.time.YearMonth.parse(month.value).minusMonths(1).toString()
    }

    fun nextMonth() {
        val now = java.time.YearMonth.now()
        val m = java.time.YearMonth.parse(month.value).plusMonths(1)
        month.value = if (m.isAfter(now)) now.toString() else m.toString()
    }

    fun isCurrentMonth(): Boolean = month.value == Fmt.month()

    fun addTx(
        type: String,
        amount: Double,
        catId: String,
        note: String,
        walletId: String = "",
        date: String = Fmt.today()
    ) {
        if (amount <= 0) return
        viewModelScope.launch {
            dao.insertTx(
                Tx(
                    id = Fmt.newId("t"),
                    type = type,
                    amount = amount,
                    catId = catId,
                    note = note.trim(),
                    walletId = walletId,
                    date = date,
                    createdAt = System.currentTimeMillis()
                )
            )
            com.nelyousry.masareef.widget.MasareefWidget.refresh(appCtx)
        }
    }

    fun deleteTx(tx: Tx) {
        viewModelScope.launch {
            dao.deleteTx(tx)
            com.nelyousry.masareef.widget.MasareefWidget.refresh(appCtx)
        }
    }

    fun restoreTx(tx: Tx) { viewModelScope.launch { dao.insertTx(tx) } }

    fun updateTx(tx: Tx) { viewModelScope.launch { dao.updateTx(tx) } }

    fun addCat(name: String) {
        val n = name.trim()
        if (n.isEmpty()) return
        val palette = longArrayOf(0xFFF97316, 0xFF38BDF8, 0xFFA78BFA, 0xFFF43F5E, 0xFF22D3EE, 0xFF34D399)
        viewModelScope.launch {
            dao.upsertCat(Cat(id = Fmt.newId("c"), name = n, icon = "🏷️", color = palette.random()))
        }
    }

    fun addGoal(name: String, target: Double) {
        val n = name.trim()
        if (n.isEmpty() || target <= 0) return
        viewModelScope.launch {
            dao.upsertGoal(Goal(id = Fmt.newId("g"), name = n, target = target))
        }
    }

    /** التوفير بيخرج من المحفظة: حركة type=save، وبتتحسب في الهدف مش في مصروف الشهر. */
    fun contribute(goal: Goal, amount: Double, walletId: String = "") {
        if (amount <= 0) return
        val take = amount.coerceAtMost(goal.target - goal.saved)
        if (take <= 0) return
        viewModelScope.launch {
            dao.upsertGoal(goal.copy(saved = goal.saved + take))
            dao.insertTx(
                Tx(
                    id = Fmt.newId("t"),
                    type = "save",
                    amount = take,
                    catId = "",
                    note = goal.name,
                    walletId = walletId,
                    goalId = goal.id,
                    date = Fmt.today(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun withdraw(goal: Goal, amount: Double, walletId: String = "") {
        if (amount <= 0) return
        val give = amount.coerceAtMost(goal.saved)
        if (give <= 0) return
        viewModelScope.launch {
            dao.upsertGoal(goal.copy(saved = goal.saved - give))
            dao.insertTx(
                Tx(
                    id = Fmt.newId("t"),
                    type = "unsave",
                    amount = give,
                    catId = "",
                    note = goal.name,
                    walletId = walletId,
                    goalId = goal.id,
                    date = Fmt.today(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch { dao.upsertGoal(goal.copy(archived = true)) }
    }

    fun addWallet(name: String, opening: Double) {
        val n = name.trim()
        if (n.isEmpty()) return
        viewModelScope.launch {
            dao.upsertWallet(Wallet(id = Fmt.newId("w"), name = n, opening = opening))
        }
    }

    fun setBudget(cat: Cat, budget: Double) {
        viewModelScope.launch { dao.upsertCat(cat.copy(budget = budget)) }
    }

    fun importJson(text: String, onDone: (Importer.Result) -> Unit) {
        val parsed = Importer.parse(text)
        if (parsed == null) {
            onDone(Importer.Result(0, 0, "الملف مش نسخة من مصاريفي"))
            return
        }
        val (cats, txs) = parsed
        viewModelScope.launch {
            if (cats.isNotEmpty()) dao.insertCats(cats)
            if (txs.isNotEmpty()) dao.insertTxs(txs)
            onDone(Importer.Result(cats.size, txs.size))
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            dao.clearTxs()
            dao.clearCats()
        }
    }
}
