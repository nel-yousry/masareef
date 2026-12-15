package com.nelyousry.masareef.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import com.nelyousry.masareef.data.Calc
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.data.Tx
import com.nelyousry.masareef.data.Wallet

@Composable
fun WalletsScreen(vm: MainVm, wallets: List<Wallet>, allTxs: List<Tx>, onBack: () -> Unit) {
    var adding by remember { mutableStateOf(false) }
    val total = Calc.totalBalance(wallets, allTxs)

    Box(Modifier.fillMaxWidth()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("المحافظ", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onBack) { Text("رجوع") }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("إجمالي اللي معاك", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Fmt.money(total), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (wallets.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("مفيش محافظ", fontWeight = FontWeight.SemiBold)
                            Text(
                                "ضيف كاش أو محفظة إلكترونية.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(wallets, key = { it.id }) { w ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(36.dp).background(Color(w.color).copy(alpha = 0.18f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) { Text(w.icon, fontSize = 16.sp) }
                            Spacer(Modifier.width(10.dp))
                            Text(w.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            Text(Fmt.money(Calc.walletBalance(w, allTxs)), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item { Spacer(Modifier.size(70.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = { adding = true },
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("محفظة") }
        )
    }

    if (adding) {
        var name by remember { mutableStateOf("") }
        var opening by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text("محفظة جديدة") },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        label = { Text("الاسم") }
                    )
                    OutlinedTextField(
                        value = opening,
                        onValueChange = { opening = it.filter { c -> c.isDigit() || c == '.' } },
                        singleLine = true,
                        label = { Text("الرصيد الابتدائي") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addWallet(name, opening.toDoubleOrNull() ?: 0.0)
                    adding = false
                }) { Text("ضيف") }
            },
            dismissButton = { TextButton(onClick = { adding = false }) { Text("إلغاء") } }
        )
    }
}
