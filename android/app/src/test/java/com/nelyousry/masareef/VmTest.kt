package com.nelyousry.masareef

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.nelyousry.masareef.data.AppDb
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.MainVm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class VmTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        Dispatchers.setMain(UnconfinedTestDispatcher())
        runBlocking {
            val dao = AppDb.get(app).dao()
            dao.clearTxs()
            dao.clearCats()
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun pumpUntil(what: String, cond: () -> Boolean) {
        val end = System.currentTimeMillis() + 5000
        while (System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper()
            if (cond()) return
            Thread.sleep(20)
        }
        throw AssertionError("timeout: " + what)
    }

    @Test
    fun viewModelAddCategoryReachesRoom() = runBlocking {
        val dao = AppDb.get(app).dao()
        MainVm(app).addCat("أكل")
        pumpUntil("category inserted") { runBlocking { dao.cats().first().isNotEmpty() } }
    }

    @Test
    fun viewModelAddTransactionReachesRoom() = runBlocking {
        val dao = AppDb.get(app).dao()
        val vm = MainVm(app)
        vm.addCat("أكل")
        pumpUntil("category") { runBlocking { dao.cats().first().isNotEmpty() } }
        val catId = dao.cats().first().first().id
        vm.addTx(type = "expense", amount = 125.0, catId = catId, note = "غدا")
        pumpUntil("tx inserted") { runBlocking { dao.monthTxs(Fmt.month()).first().isNotEmpty() } }
        assertTrue(dao.monthTxs(Fmt.month()).first().first().amount == 125.0)
    }
}
