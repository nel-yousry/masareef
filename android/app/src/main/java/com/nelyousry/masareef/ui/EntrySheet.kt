package com.nelyousry.masareef.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.data.Tx

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrySheet(
    vm: MainVm,
    cats: List<Cat>,
    wallets: List<com.nelyousry.masareef.data.Wallet>,
    editing: Tx?,
    initialType: String,
    prefillAmount: Double = 0.0,
    prefillNote: String = "",
    inline: Boolean = false,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current

    var amount by remember {
        mutableStateOf(editing?.let { Fmt.num(it.amount) } ?: if (prefillAmount > 0) Fmt.num(prefillAmount) else "")
    }
    var type by remember { mutableStateOf(editing?.type ?: initialType) }
    var catId by remember { mutableStateOf(editing?.catId ?: cats.firstOrNull()?.id ?: "") }
    var walletId by remember { mutableStateOf(editing?.walletId ?: wallets.firstOrNull()?.id ?: "") }
    var note by remember { mutableStateOf(editing?.note ?: prefillNote) }
    var addingCat by remember { mutableStateOf(false) }

    // لو التصنيفات لسه اتعملت من جوه الشيت، اختار آخر واحد أوتوماتيك
    LaunchedEffect(cats) {
        if (cats.isNotEmpty() && cats.none { it.id == catId }) catId = cats.last().id
    }

    LaunchedEffect(wallets) {
        if (wallets.isNotEmpty() && wallets.none { it.id == walletId }) walletId = wallets.first().id
    }

    fun press(k: String) {
        when (k) {
            "⌫" -> if (amount.isNotEmpty()) amount = amount.dropLast(1)
            "." -> if (!amount.contains(".")) amount = if (amount.isEmpty()) "0." else amount + "."
            else -> if (amount.replace(".", "").length < 9) {
                amount = if (amount == "0") k else amount + k
            }
        }
    }

    fun save() {
        val v = amount.toDoubleOrNull() ?: 0.0
        if (v <= 0) return
        if (catId.isEmpty()) { addingCat = true; return }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (editing != null) {
            vm.updateTx(editing.copy(type = type, amount = v, catId = catId, note = note, walletId = walletId))
        } else {
            vm.addTx(type = type, amount = v, catId = catId, note = note, walletId = walletId)
        }
        onSaved()
    }

    val body: @Composable () -> Unit = {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp)
        ) {

            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = type == "expense",
                    onClick = { type = "expense" },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text("مصروف") }
                SegmentedButton(
                    selected = type == "income",
                    onClick = { type = "income" },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text("دخل") }
            }

            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    if (amount.isEmpty()) "0" else amount,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (amount.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "ج.م",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 7.dp)
                )
            }

            Spacer(Modifier.height(10.dp))
            // التصنيفات بتتسحب أفقياً، وشيب «+» ثابت بره الليست عشان يبان كامل دايماً
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
                ) {
                    items(cats, key = { it.id }) { c ->
                        FilterChip(
                            selected = c.id == catId,
                            onClick = { catId = c.id },
                            label = { Text(c.icon + " " + c.name) }
                        )
                    }
                }
                FilterChip(
                    selected = false,
                    onClick = { addingCat = true },
                    label = { Text("+ تصنيف") }
                )
            }

            if (wallets.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
            ) {
                    items(wallets, key = { it.id }) { w ->
                        FilterChip(
                            selected = w.id == walletId,
                            onClick = { walletId = w.id },
                            label = { Text(w.icon + " " + w.name) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                singleLine = true,
                placeholder = { Text("ملاحظة") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "⌫")
            )
            keys.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { k ->
                        TextButton(
                            onClick = { press(k) },
                            modifier = Modifier.weight(1f).height(54.dp)
                        ) {
                            if (k == "⌫") Text("⌫", fontSize = 22.sp)
                            else Text(k, fontSize = 22.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { save() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = (amount.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text(if (editing != null) "احفظ التعديل" else "حفظ", fontSize = 17.sp)
            }
        }
    }

    if (inline) {
        androidx.compose.material3.Surface(color = MaterialTheme.colorScheme.surface) { body() }
    } else {
        ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) { body() }
    }

    if (addingCat) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addingCat = false },
            title = { Text("تصنيف جديد") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("الاسم") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addCat(name)
                    addingCat = false
                }) { Text("ضيف") }
            },
            dismissButton = { TextButton(onClick = { addingCat = false }) { Text("إلغاء") } }
        )
    }
}
