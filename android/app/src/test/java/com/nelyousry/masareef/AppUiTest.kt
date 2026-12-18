package com.nelyousry.masareef

import androidx.compose.ui.test.hasScrollAction
import androidx.test.core.app.ApplicationProvider
import com.nelyousry.masareef.data.AppDb
import kotlinx.coroutines.runBlocking
import org.junit.Before
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import kotlinx.coroutines.flow.first
import org.robolectric.shadows.ShadowLooper
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xhdpi")
class AppUiTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun mainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun resetDispatcher() {
        Dispatchers.resetMain()
    }

    @Before
    fun emptyDatabase() = runBlocking {
        val dao = AppDb.get(ApplicationProvider.getApplicationContext()).dao()
        dao.clearTxs()
        dao.clearCats()
    }

    @Test
    fun appLaunchesAndHomeComposes() {
        compose.onNodeWithText("الرئيسية").assertExists()
        compose.onNodeWithText("المظاريف").assertExists()
        compose.onNodeWithText("مفيش تصنيفات لسه").assertExists()
        // آخر الشاشة في LazyColumn، فلازم نسكرول ليها
        compose.onAllNodes(hasScrollAction())[0].performScrollToNode(hasText("مفيش حركات الشهر ده"))
        compose.onNodeWithText("مفيش حركات الشهر ده").assertExists()
    }

    @Test
    fun swipeDeleteRemovesTransaction() {
        val dao = AppDb.get(ApplicationProvider.getApplicationContext()).dao()
        runBlocking {
            dao.upsertCat(com.nelyousry.masareef.data.Cat(id = "c-sw", name = "مواصلات"))
            dao.insertTx(
                com.nelyousry.masareef.data.Tx(
                    id = "t-sw", type = "expense", amount = 80.0, catId = "c-sw",
                    note = "", date = com.nelyousry.masareef.data.Fmt.today(), createdAt = 1L
                )
            )
        }
        compose.waitForIdle()

        // روح لتاب الحركات
        compose.onNodeWithText("الحركات").performClick()
        compose.waitForIdle()

        // اسحب السطر لليسار
        compose.onNodeWithText("80", substring = true).performTouchInput { swipeLeft() }

        compose.waitUntil(8_000) {
            ShadowLooper.idleMainLooper()
            runBlocking { dao.monthTxs(com.nelyousry.masareef.data.Fmt.month()).first().isEmpty() }
        }
    }

    @Test
    fun entrySheetSavesTransaction() {
        // تصنيف موجود من الأول (زي مستخدم عنده تصنيفات)
        val dao = AppDb.get(ApplicationProvider.getApplicationContext()).dao()
        runBlocking { dao.upsertCat(com.nelyousry.masareef.data.Cat(id = "c-test", name = "أكل")) }
        compose.waitForIdle()

        // 1. افتح الشيت
        compose.onNodeWithText("مصروف", useUnmergedTree = true).performClick()
        compose.onNodeWithText("حفظ").assertExists()

        // 2. اكتب 125 على لوحة الأرقام
        compose.onNodeWithText("1").performScrollTo().performClick()
        compose.onNodeWithText("2").performScrollTo().performClick()
        compose.onNodeWithText("5").performScrollTo().performClick()

        // 3. احفظ
        compose.onNodeWithText("حفظ").performScrollTo().performClick()

        // 4. الحركة اتكتبت في Room
        compose.waitUntil(8_000) {
            ShadowLooper.idleMainLooper()
            runBlocking { dao.monthTxs(com.nelyousry.masareef.data.Fmt.month()).first().isNotEmpty() }
        }

        // 5. والحركة ظاهرة في الرئيسية (سطر فيه التصنيف والمبلغ)
        // «النهاردة» موجودة في سطر الحركة بس، مش في شيب التصنيف جوه الشيت
        val rowMatcher = hasText("125", substring = true) and hasText("أكل", substring = true) and
            hasText("النهاردة", substring = true)
        compose.onAllNodes(hasScrollAction())[0].performScrollToNode(rowMatcher)
        compose.onNode(rowMatcher).assertExists()
    }
}
