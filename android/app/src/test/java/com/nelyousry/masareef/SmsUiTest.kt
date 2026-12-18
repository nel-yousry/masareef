package com.nelyousry.masareef

import android.Manifest
import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.nelyousry.masareef.sms.SmsParser
import com.nelyousry.masareef.sms.SmsReader
import com.nelyousry.masareef.ui.MasareefTheme
import com.nelyousry.masareef.ui.SmsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SmsUiTest {

    @get:Rule
    val compose = createComposeRule()

    private val fake = listOf(
        SmsReader.Msg(
            id = "1",
            address = "CIB",
            body = "تم خصم EGP 249.00 من بطاقتك المنتهية بـ 4321 لدى CARREFOUR CITY STARS. رصيدك المتاح 1,204.50 EGP",
            date = 0L
        ),
        SmsReader.Msg(
            id = "2",
            address = "VALU",
            body = "تم إيداع مبلغ 500 ج.م في محفظتك",
            date = 0L
        )
    )

    @Test
    fun reviewListParsesAndSaves() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.READ_SMS)

        var saved: SmsParser.Parsed? = null
        compose.setContent {
            MasareefTheme(dark = true) {
                SmsScreen(
                    onBack = {},
                    onSave = { p, _ -> saved = p },
                    fetcher = { fake }
                )
            }
        }

        // الرسالتين ظاهرين بالمبلغ الصح
        compose.onNodeWithText("−249", substring = true).assertExists()
        compose.onNodeWithText("+500", substring = true).assertExists()

        // التسجيل بيرجع المبلغ والنوع
        compose.onAllNodesWithText("سجّلها")[0].performClick()
        assertNotNull(saved)
        assertEquals(249.0, saved!!.amount, 0.001)
        assertEquals("expense", saved!!.type)
    }

    @Test
    fun permissionScreenWhenNotGranted() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.READ_SMS)

        compose.setContent {
            MasareefTheme(dark = true) {
                SmsScreen(onBack = {}, onSave = { _, _ -> }, fetcher = { fake })
            }
        }
        compose.onNodeWithText("اسمح بقراءة رسايل البنك").assertExists()
    }
}
