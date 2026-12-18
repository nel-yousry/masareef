package com.nelyousry.masareef

import android.app.Application
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.nelyousry.masareef.data.AppDb
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.Tx
import com.nelyousry.masareef.data.Wallet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xhdpi")
class ShotTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun seed() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking {
            val dao = AppDb.get(app).dao()
            dao.clearTxs(); dao.clearCats()
            dao.upsertWallet(Wallet(id = "w1", name = "كاش", opening = 1500.0))
            listOf(
                Cat("c1", "أكل وشرب", "🍔", 0xFFF97316, 2000.0),
                Cat("c2", "مواصلات", "🚌", 0xFF38BDF8, 600.0),
                Cat("c3", "بيت وفواتير", "🏠", 0xFFF43F5E, 1200.0)
            ).forEach { dao.upsertCat(it) }
            dao.insertTx(Tx("t1", "expense", 185.0, "c1", "غدا بره", "w1", "", Fmt.today(), 1L))
            dao.insertTx(Tx("t2", "expense", 60.0, "c2", "", "w1", "", Fmt.today(), 2L))
            dao.insertTx(Tx("t3", "expense", 900.0, "c3", "إيجار", "w1", "", Fmt.today(), 3L))
            dao.insertTx(Tx("t4", "income", 6000.0, "", "راتب", "w1", "", Fmt.today(), 4L))
        }
        compose.waitForIdle()
    }

    @After
    fun tearDown() {
        // ننضف البيانات عشان ما نلوثش باقي الاختبارات
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking {
            val dao = AppDb.get(app).dao()
            dao.clearTxs(); dao.clearCats()
        }
        Dispatchers.resetMain()
    }

    @Test
    fun scrolled() {
        compose.onAllNodes(androidx.compose.ui.test.hasScrollAction())[0]
            .performTouchInput { swipeUp() }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("/tmp/shots/05-home-end.png")
    }

    @Test
    fun shots() {
        compose.onRoot().captureRoboImage("/tmp/shots/01-home.png")

        fun tapRoot(fx: Float, fy: Float) {
            compose.onRoot().performTouchInput { click(Offset(width * fx, height * fy)) }
            compose.waitForIdle()
        }
        // FAB «مصروف» bottom-left in RTL
        tapRoot(0.18f, 0.855f)
        compose.onAllNodes(androidx.compose.ui.test.isRoot())[0]
            .captureRoboImage("/tmp/shots/02-entry-a.png")
        compose.onAllNodes(androidx.compose.ui.test.isRoot())[1]
            .captureRoboImage("/tmp/shots/02-entry-b.png")
        compose.onAllNodes(androidx.compose.ui.test.isRoot())[1]
            .performTouchInput { click(Offset(width * 0.5f, height * 0.04f)) }
        compose.waitForIdle()
        tapRoot(0.62f, 0.955f) // الحركات
        compose.onRoot().captureRoboImage("/tmp/shots/03-txs.png")
        tapRoot(0.12f, 0.955f) // الإعدادات
        compose.onRoot().captureRoboImage("/tmp/shots/04-settings.png")
    }
}
