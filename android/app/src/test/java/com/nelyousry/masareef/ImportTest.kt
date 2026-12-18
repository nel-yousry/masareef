package com.nelyousry.masareef

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.nelyousry.masareef.data.AppDb
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.Importer
import com.nelyousry.masareef.data.MainVm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
class ImportTest {

    private lateinit var app: Application

    // نفس شكل الملف اللي بيصدّره التطبيق القديم
    private val fixture = """
    {
      "app": "masareef", "v": 1, "exportedAt": "2026-12-14T22:00:00Z",
      "data": {
        "cats": [
          { "id": "c1", "name": "أكل", "icon": "🍔", "color": "#f97316", "budget": 500, "archived": false },
          { "id": "c2", "name": "مواصلات", "icon": "🚌", "color": "#38bdf8", "budget": 0, "archived": false },
          { "name": "ناقص آي دي" }
        ],
        "txs": [
          { "id": "t1", "type": "expense", "amount": 120.5, "catId": "c1", "note": "غدا", "date": "2026-09-13", "createdAt": 1765600000000 },
          { "id": "t2", "type": "income", "amount": 900, "catId": "", "note": "", "date": "2026-09-01", "createdAt": 1765500000000 },
          { "id": "t3", "type": "transfer", "amount": 50, "catId": "c1", "note": "", "date": "2026-09-02" },
          { "id": "t4", "type": "expense", "amount": 0, "catId": "c1", "note": "", "date": "2026-09-02" }
        ]
      }
    }
    """.trimIndent()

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
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun parsesExportAndSkipsBrokenRows() {
        val parsed = Importer.parse(fixture)!!
        val (cats, txs) = parsed
        assertEquals(2, cats.size)                 // التصنيف الناقص اتشال
        assertEquals("أكل", cats[0].name)
        assertEquals(500.0, cats[0].budget, 0.001)
        assertEquals(0xFFF97316, cats[0].color)     // لون من hex
        assertEquals(2, txs.size)                   // transfer و مبلغ صفر اتشالوا
        assertEquals(120.5, txs[0].amount, 0.001)
        assertEquals("income", txs[1].type)
    }

    @Test
    fun importsIntoRoomAndShowsInMonth() = runBlocking {
        val dao = AppDb.get(app).dao()
        var result: Importer.Result? = null
        MainVm(app).importJson(fixture) { result = it }

        val end = System.currentTimeMillis() + 5000
        while (System.currentTimeMillis() < end && result == null) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue("import finished", result != null && result!!.ok)
        assertEquals(2, result!!.cats)
        assertEquals(2, result!!.txs)

        val cats = dao.cats().first()
        assertEquals(2, cats.size)
        // الحركات المستوردة بتظهر في شهرها
        val sep = dao.monthTxs("2026-09").first()
        assertEquals(2, sep.size)
        assertTrue(sep.any { it.amount == 120.5 })
        // والشهر الحالي فاضي
        assertTrue(dao.monthTxs(Fmt.month()).first().isEmpty())
    }

    @Test
    fun rejectsFileThatIsNotABackup() = runBlocking {
        var result: Importer.Result? = null
        MainVm(app).importJson("{\"hello\":1}") { result = it }
        val end = System.currentTimeMillis() + 3000
        while (System.currentTimeMillis() < end && result == null) {
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
        assertTrue(result != null && !result!!.ok)
    }
}
