package com.nelyousry.masareef.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Switch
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
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.notify.Reminders

@Composable
fun SettingsScreen(
    vm: MainVm,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onClear: () -> Unit,
    onOpenWallets: () -> Unit = {},
    walletCount: Int = 0,
    onOpenGoals: () -> Unit = {},
    goalCount: Int = 0,
    onOpenSms: () -> Unit = {}
) {
    var confirm by remember { mutableStateOf(false) }
    var importMsg by remember { mutableStateOf<String?>(null) }
    var reminderOpen by remember { mutableStateOf(false) }
    var askNotify by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var reminderOn by remember { mutableStateOf(Reminders.isOn(ctx)) }
    val notifyPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) {
            reminderOn = true
            Reminders.set(ctx, true, Reminders.hour(ctx), Reminders.minute(ctx))
        } else {
            reminderOn = false
            Reminders.set(ctx, false, Reminders.hour(ctx), Reminders.minute(ctx))
        }
    }

    fun notificationsAllowed(): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = runCatching {
            ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull() ?: ""
        vm.importJson(text) { r ->
            importMsg = if (r.ok) "اتضاف " + r.txs + " حركة و " + r.cats + " تصنيف" else (r.error ?: "فشل الاستيراد")
        }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("الإعدادات", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp).clickable { onOpenWallets() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("المحافظ")
                Text("$walletCount", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp).clickable { onOpenSms() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("رسائل البنك")
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp).clickable { onOpenGoals() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("أهداف التوفير")
                Text("$goalCount", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp).clickable { reminderOpen = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("تذكير يومي")
                    Text(
                        if (reminderOn)
                            String.format("%02d:%02d", Reminders.hour(ctx), Reminders.minute(ctx))
                        else "مقفول",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = reminderOn,
                    onCheckedChange = { on ->
                        if (!on) {
                            reminderOn = false
                            Reminders.set(ctx, false, Reminders.hour(ctx), Reminders.minute(ctx))
                        } else if (notificationsAllowed()) {
                            reminderOn = true
                            Reminders.set(ctx, true, Reminders.hour(ctx), Reminders.minute(ctx))
                        } else {
                            askNotify = true
                        }
                    }
                )
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("الوضع الليلي")
                Switch(checked = dark, onCheckedChange = { onToggleTheme() })
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    "استيراد نسخة",
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { picker.launch(arrayOf("application/json", "text/plain", "*/*")) }
                )
                Text(
                    "من ملف صدّرته من النسخة القديمة.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                importMsg?.let {
                    Text(it, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    "امسح كل البيانات",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { confirm = true }
                )
                Text(
                    "بيمسح الحركات والتصنيفات.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            "بياناتك على تليفونك بس، مفيش حساب ومفيش سيرفر.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("تمسح كل حاجة؟") },
            text = { Text("مش بترجع.") },
            confirmButton = {
                TextButton(onClick = {
                    onClear()
                    confirm = false
                }) { Text("امسح") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("إلغاء") } }
        )
    }

    if (reminderOpen) {
        var h by remember { mutableStateOf(Reminders.hour(ctx).toString()) }
        var m by remember { mutableStateOf(Reminders.minute(ctx).toString()) }
        AlertDialog(
            onDismissRequest = { reminderOpen = false },
            title = { Text("وقت التذكير") },
            text = {
                Column {
                    OutlinedTextField(
                        value = h,
                        onValueChange = { v -> h = v.filter { it.isDigit() }.take(2) },
                        singleLine = true,
                        label = { Text("الساعة (0-23)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = m,
                        onValueChange = { v -> m = v.filter { it.isDigit() }.take(2) },
                        singleLine = true,
                        label = { Text("الدقيقة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val hh = (h.toIntOrNull() ?: 21).coerceIn(0, 23)
                    val mm = (m.toIntOrNull() ?: 0).coerceIn(0, 59)
                    reminderOn = true
                    Reminders.set(ctx, true, hh, mm)
                    reminderOpen = false
                }) { Text("احفظ") }
            },
            dismissButton = { TextButton(onClick = { reminderOpen = false }) { Text("إلغاء") } }
        )
    }

    if (askNotify) {
        AlertDialog(
            onDismissRequest = { askNotify = false },
            title = { Text("محتاج إذن الإشعارات") },
            text = {
                Text("التذكير بيوصلك كإشعار على التليفون، فمحتاج تسمح بالإشعارات للتطبيق ده. مفيش أي حاجة تانية بتتبعت.")
            },
            confirmButton = {
                TextButton(onClick = {
                    askNotify = false
                    if (Build.VERSION.SDK_INT >= 33) {
                        notifyPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        reminderOn = true
                        Reminders.set(ctx, true, Reminders.hour(ctx), Reminders.minute(ctx))
                    }
                }) { Text("اسمح") }
            },
            dismissButton = { TextButton(onClick = { askNotify = false }) { Text("مش دلوقتي") } }
        )
    }
}
