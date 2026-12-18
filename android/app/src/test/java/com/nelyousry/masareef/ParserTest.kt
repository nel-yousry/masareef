package com.nelyousry.masareef

import com.nelyousry.masareef.sms.SmsParser
import org.junit.Assert.assertEquals
import org.junit.Test

/** كل النصوص هنا مكتوبة بالاصطناع للاختبار — مفيش رسالة بنك حقيقية. */
class ParserTest {

    @Test
    fun currencyBeforeAmount() {
        val p = SmsParser.parse("تم خصم EGP 249.00 من بطاقتك المنتهية بـ 4321 لدى CARREFOUR CITY STARS. رصيدك المتاح 1,204.50 EGP")
        assertEquals(249.0, p.amount, 0.001)
        assertEquals("expense", p.type)
        assertEquals("ok", p.confidence)
        assertEquals("CARREFOUR CITY STARS", p.merchant)
        assertEquals("4321", p.card)
    }

    @Test
    fun currencyAfterAmount() {
        val p = SmsParser.parse("تم شراء بمبلغ 120.00 ج.م من TALABAT")
        assertEquals(120.0, p.amount, 0.001)
        assertEquals("expense", p.type)
        assertEquals("TALABAT", p.merchant)
    }

    @Test
    fun depositIsIncome() {
        val p = SmsParser.parse("تم إيداع مبلغ 500 ج.م في محفظتك. رصيدك الحالي 1,820 ج.م")
        assertEquals(500.0, p.amount, 0.001)
        assertEquals("income", p.type)
    }

    @Test
    fun balanceIsNotMistakenForTheAmount() {
        val p = SmsParser.parse("تم خصم 250.00 جنيه من حسابك، رصيدك 1,200 جنيه")
        assertEquals(250.0, p.amount, 0.001)
    }

    @Test
    fun unknownDirectionNeedsTeaching() {
        val p = SmsParser.parse("عملية رقم 883421 بمبلغ 75.50 EGP على الحساب 2291")
        assertEquals(75.5, p.amount, 0.001)
        assertEquals("amountOnly", p.confidence)
        assertEquals("", p.type)
    }

    @Test
    fun learnedRulePicksTheNumberTheUserChose() {
        // رسالة مفيهاش عملة ولا كلمة اتجاه: مفيش مبلغ أكيد
        val body = "تنبيه: 12/09 صرف 300 على الحساب 7788"
        assertEquals("none", SmsParser.parse(body).confidence)

        // الأرقام في الرسالة: 12، 09، 300، 7788 — المستخدم دوس على 300
        val after = SmsParser.parse(body, SmsParser.Rule(type = "expense", index = 2))
        assertEquals(300.0, after.amount, 0.001)
        assertEquals("expense", after.type)
        assertEquals("ok", after.confidence)
    }

    @Test
    fun emptyTextIsNone() {
        assertEquals("none", SmsParser.parse("").confidence)
        assertEquals("none", SmsParser.parse("رسالة عادية من صاحبك").confidence)
    }
}
