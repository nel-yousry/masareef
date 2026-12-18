package com.nelyousry.masareef.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.data.Tx

@Composable
fun HomeScreen(
    vm: MainVm,
    cats: List<Cat>,
    txs: List<Tx>,
    month: String,
    onOpenEntry: () -> Unit,
    onEdit: (Tx) -> Unit
) {
    val expense = txs.filter { it.type == "expense" }.sumOf { it.amount }
    val income = txs.filter { it.type == "income" }.sumOf { it.amount }
    val budget = cats.sumOf { it.budget }
    val left = if (budget > 0) budget - expense else income - expense
    val spentByCat = txs.filter { it.type == "expense" }.groupBy { it.catId }
        .mapValues { e -> e.value.sumOf { it.amount } }

    var addingCat by remember { mutableStateOf(false) }
    var budgetFor by remember { mutableStateOf<Cat?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { vm.prevMonth() }) {
                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = "الشهر السابق")
                }
                Text(Fmt.monthLabel(month), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { vm.nextMonth() }, enabled = !vm.isCurrentMonth()) {
                    Icon(Icons.Filled.KeyboardArrowLeft, contentDescription = "الشهر التالي")
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        if (budget > 0) "المتبقي من الميزانية" else "المتبقي الشهر ده",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        Fmt.money(left),
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (left < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MiniStat("المصروف", Fmt.num(expense))
                        MiniStat("الدخل", Fmt.num(income))
                        MiniStat("الميزانية", Fmt.num(budget))
                    }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("المظاريف", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                TextButton(onClick = { addingCat = true }) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تصنيف")
                }
            }
        }

        if (cats.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("مفيش تصنيفات لسه", fontWeight = FontWeight.SemiBold)
                        Text(
                            "ضيف تصنيف واحد على الأقل عشان تسجل أول مصروف.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(cats, key = { it.id }) { c ->
                EnvelopeRow(
                    cat = c,
                    spent = spentByCat[c.id] ?: 0.0,
                    onClick = { budgetFor = c }
                )
            }
        }

        item {
            Text(
                "آخر الحركات",
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (txs.isEmpty()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("مفيش حركات الشهر ده", fontWeight = FontWeight.SemiBold)
                        Text(
                            "دوس «مصروف» وسجّل أول واحد.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(txs.take(6), key = { it.id }) { t ->
                TxRow(tx = t, cats = cats, onClick = { onEdit(t) })
            }
        }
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
                    label = { Text("الاسم") }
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

    budgetFor?.let { c ->
        var value by remember(c.id) { mutableStateOf(if (c.budget > 0) Fmt.num(c.budget) else "") }
        AlertDialog(
            onDismissRequest = { budgetFor = null },
            title = { Text("ميزانية " + c.name) },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("مبلغ الشهر") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.setBudget(c, value.toDoubleOrNull() ?: 0.0)
                    budgetFor = null
                }) { Text("احفظ") }
            },
            dismissButton = { TextButton(onClick = { budgetFor = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EnvelopeRow(cat: Cat, spent: Double, onClick: () -> Unit) {
    val pct = if (cat.budget > 0) (spent / cat.budget).coerceIn(0.0, 1.0).toFloat() else 0f
    val over = cat.budget > 0 && spent > cat.budget
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).background(Color(cat.color).copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(cat.icon, fontSize = 16.sp) }
                Spacer(Modifier.width(10.dp))
                Text(cat.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                Text(
                    if (cat.budget > 0) Fmt.num(spent) + " / " + Fmt.num(cat.budget) else Fmt.num(spent),
                    fontSize = 13.sp,
                    color = if (over) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (cat.budget > 0) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = if (over) MaterialTheme.colorScheme.error else Color(cat.color)
                )
            }
        }
    }
}

@Composable
fun TxRow(tx: Tx, cats: List<Cat>, onClick: () -> Unit) {
    val cat = cats.firstOrNull { it.id == tx.catId }
    val isIncome = tx.type == "income"
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).background(
                    Color(cat?.color ?: 0xFF94A3B8).copy(alpha = 0.18f),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) { Text(cat?.icon ?: "🏷️", fontSize = 16.sp) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    tx.note.ifBlank { cat?.name ?: "حركة" },
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    Fmt.dayLabel(tx.date) + (if (tx.note.isNotBlank() && cat != null) " · " + cat.name else ""),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                (if (isIncome) "+" else "−") + Fmt.num(tx.amount),
                fontWeight = FontWeight.SemiBold,
                color = if (isIncome) Color(0xFF2DD4A7) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
