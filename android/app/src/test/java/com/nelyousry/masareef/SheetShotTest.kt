package com.nelyousry.masareef

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.data.Wallet
import com.nelyousry.masareef.ui.EntrySheet
import com.nelyousry.masareef.ui.MasareefTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

/** شيت التسجيل بيتصوّر مباشرة كـ content، مش من خلال نافذة الديالوج. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xhdpi")
class SheetShotTest {

    @get:Rule
    val compose = createComposeRule()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun entrySheetRenders() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainVm(app)
        val cats = listOf(
            Cat("c1", "أكل وشرب", "🍔", 0xFFF97316, 2000.0),
            Cat("c2", "مواصلات", "🚌", 0xFF38BDF8, 600.0),
            Cat("c3", "بيت وفواتير", "🏠", 0xFFF43F5E, 1200.0)
        )
        val wallets = listOf(Wallet(id = "w1", name = "كاش", opening = 1500.0))
        compose.setContent {
            MasareefTheme(dark = true) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                EntrySheet(
                    vm = vm,
                    cats = cats,
                    wallets = wallets,
                    editing = null,
                    initialType = "expense",
                    prefillAmount = 0.0,
                    onDismiss = {},
                    onSaved = {},
                    inline = true
                )
              }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("/tmp/shots/06-sheet.png")
    }
}
