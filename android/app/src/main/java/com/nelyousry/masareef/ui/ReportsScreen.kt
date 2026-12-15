package com.nelyousry.masareef.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nelyousry.masareef.data.Calc
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.Tx

@Composable
fun ReportsScreen(cats: List<Cat>, txs: List<Tx>, allTxs: List<Tx>, month: String) {
    val expense = Calc.expense(txs)
    val income = Calc.income(txs)
    val spent = Calc.spentByCat(txs)
    val months = Fmt.lastMonths(6)
    val series = Calc.monthlyExpenses(allTxs, months)
    val max = (series.maxOfOrNull { it.second } ?: 0.0).coerceAtLeast(1.0)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("التقارير", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        Fmt.monthLabel(month),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat("المصروف", Fmt.num(expense))
                        Stat("الدخل", Fmt.num(income))
                        Stat("الفرق", Fmt.num(income - expense))
                    }
                }
            }
        }

        item {
            Text("آخر 6 شهور", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    Modifier.fillMaxWidth().height(140.dp).padding(14.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    series.forEach { (m, v) ->
                        Column(
                            Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height((8 + (v / max) * 80).dp)
                                    .background(
                                        if (m == month) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(6.dp)
                                    )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                Fmt.monthLabel(m).substringBefore(" "),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("حسب التصنيف", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        if (cats.isEmpty() || spent.isEmpty()) {
            item {
                Text(
                    "سجّل مصاريف الأول.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(cats.filter { (spent[it.id] ?: 0.0) > 0 }, key = { it.id }) { c ->
                val v = spent[c.id] ?: 0.0
                val pct = if (expense > 0) (v / expense).toFloat() else 0f
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.icon + " " + c.name, fontSize = 14.sp)
                            Text(Fmt.num(v) + " · " + (pct * 100).toInt() + "%", fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(pct)
                                    .height(6.dp)
                                    .background(Color(c.color), RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
