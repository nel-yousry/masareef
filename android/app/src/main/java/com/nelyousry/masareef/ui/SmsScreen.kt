package com.nelyousry.masareef.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.sms.SmsParser
import com.nelyousry.masareef.sms.SmsReader

/** شاشة رسايل البنك: إذن واضح، قائمة مراجعة، وتسجيل بعد التأكيد. */
@Composable
fun SmsScreen(
    onBack: () -> Unit,
    onSave: (SmsParser.Parsed, SmsReader.Msg) -> Unit
) {
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_SMS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var messages by remember { mutableStateOf(if (granted) SmsReader.fetch(ctx) else emptyList()) }
    var ignored by remember { mutableStateOf(setOf<String>()) }

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
        if (ok) messages = SmsReader.fetch(ctx)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("رسائل البنك", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onBack) { Text("رجوع") }
            }
        }

        if (!granted) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("محتاج إذنك الأول", fontWeight = FontWeight.SemiBold)
                        Text(
                            "بيقرا الرسايل اللي جاية من مرسلين البنوك بس — القائمة جوه التطبيق. " +
                                "مش بيقرا رسايل أي حد تاني، ومفيش رسالة بتطلع من تليفونك.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { ask.launch(Manifest.permission.READ_SMS) }) {
                            Text("اسمح بقراءة رسايل البنك")
                        }
                    }
                }
            }
        } else {
            val pending = messages.filter { !ignored.contains(it.id) }
            item {
                Text(
                    if (pending.isEmpty()) "مفيش رسايل محتاجة مراجعة" else pending.size.toString() + " رسالة محتاجة مراجعة",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(pending, key = { it.id }) { m ->
                val p = SmsParser.parse(m.body)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(m.address, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            Text(Fmt.dayLabel(Fmt.today()), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            m.body.take(220),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        if (p.amount > 0) {
                            Text(
                                (if (p.type == "income") "+" else "−") + Fmt.num(p.amount) + " ج.م" +
                                    (if (p.merchant.isNotBlank()) " · " + p.merchant else ""),
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                "مش عارف أطلّع منها مبلغ",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (p.amount > 0) {
                                Button(onClick = { onSave(p, m) }) { Text("سجّلها") }
                            }
                            TextButton(onClick = { ignored = ignored + m.id }) { Text("تجاهل") }
                        }
                    }
                }
            }
        }
    }
}
