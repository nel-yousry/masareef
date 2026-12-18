package com.nelyousry.masareef

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.nelyousry.masareef.data.AppDb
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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class GoalsTest {

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun pump(cond: () -> Boolean) {
        val end = System.currentTimeMillis() + 5000
        while (System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper()
            if (cond()) return
            Thread.sleep(20)
        }
        throw AssertionError("timeout")
    }

    @Test
    fun goalContributeAndWithdrawStayInRange() = runBlocking {
        val dao = AppDb.get(app).dao()
        val vm = MainVm(app)

        vm.addGoal("تليفون", 1000.0)
        pump { runBlocking { dao.goals().first().isNotEmpty() } }
        val goal = dao.goals().first().first()
        assertEquals(1000.0, goal.target, 0.001)

        vm.contribute(goal, 400.0)
        pump { runBlocking { dao.goals().first().first().saved == 400.0 } }

        // مش بيتعدى الهدف
        vm.contribute(dao.goals().first().first(), 5000.0)
        pump { runBlocking { dao.goals().first().first().saved == 1000.0 } }

        // ومش بينزل تحت الصفر
        vm.withdraw(dao.goals().first().first(), 5000.0)
        pump { runBlocking { dao.goals().first().first().saved == 0.0 } }
    }
}
