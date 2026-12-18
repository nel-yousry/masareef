package com.nelyousry.masareef.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nelyousry.masareef.data.Cat
import com.nelyousry.masareef.data.Fmt
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.data.Tx

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TxsScreen(
    vm: MainVm,
    cats: List<Cat>,
    txs: List<Tx>,
    month: String,
    onEdit: (Tx) -> Unit,
    onDeleted: (Tx) -> Unit
) {
    val grouped = txs.groupBy { it.date }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الحركات", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    Fmt.monthLabel(month),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (txs.isEmpty()) {
            item {
                Text(
                    "مفيش حركات الشهر ده.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        grouped.forEach { (date, list) ->
            item(key = "h-" + date) {
                Text(
                    Fmt.dayLabel(date),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            }
            items(list, key = { it.id }) { tx ->
                val state = rememberSwipeToDismissBoxState(
                    confirmValueChange = { v ->
                        if (v != SwipeToDismissBoxValue.Settled) {
                            vm.deleteTx(tx)
                            onDeleted(tx)
                            true
                        } else false
                    }
                )
                SwipeToDismissBox(
                    state = state,
                    backgroundContent = {
                        if (state.dismissDirection == SwipeToDismissBoxValue.Settled) {
                            Box(Modifier.fillMaxSize())
                        } else Box(
                            Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.18f))
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "امسح",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                ) {
                    TxRow(tx = tx, cats = cats, onClick = { onEdit(tx) })
                }
            }
        }
    }
}
