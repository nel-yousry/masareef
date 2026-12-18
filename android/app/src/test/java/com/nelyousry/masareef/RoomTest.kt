package com.nelyousry.masareef

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.nelyousry.masareef.data.AppDb
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.Tx
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RoomTest {

    private lateinit var db: AppDb

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDb::class.java).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun startsEmpty() = runTest {
        assertEquals(0, db.dao().cats().first().size)
        assertEquals(0, db.dao().monthTxs(Fmt.month()).first().size)
    }

    @Test
    fun insertThenReadMonthThenDelete() = runTest {
        val cat = Cat(id = "c1", name = "أكل", budget = 500.0)
        db.dao().upsertCat(cat)
        db.dao().insertTx(
            Tx(id = "t1", type = "expense", amount = 125.0, catId = "c1", note = "غدا", date = Fmt.today(), createdAt = 1L)
        )
        val month = db.dao().monthTxs(Fmt.month()).first()
        assertEquals(1, month.size)
        assertEquals(125.0, month[0].amount, 0.001)
        assertEquals("c1", month[0].catId)

        db.dao().deleteTx(month[0])
        assertTrue(db.dao().monthTxs(Fmt.month()).first().isEmpty())
    }
}
