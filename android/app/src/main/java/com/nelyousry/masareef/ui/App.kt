package com.nelyousry.masareef.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.BackHandler
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.data.Tx
import kotlinx.coroutines.launch

@Composable
fun MasareefApp(vm: MainVm, dark: Boolean, onToggleTheme: () -> Unit, startAction: String? = null) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var entryOpen by rememberSaveable { mutableStateOf(false) }
    var entryType by rememberSaveable { mutableStateOf("expense") }
    var editing by remember { mutableStateOf<Tx?>(null) }
    var walletsOpen by rememberSaveable { mutableStateOf(false) }
    var goalsOpen by rememberSaveable { mutableStateOf(false) }
    var smsOpen by rememberSaveable { mutableStateOf(false) }
    var smsPrefill by remember { mutableStateOf<Pair<Double, String>?>(null) }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val cats by vm.cats.collectAsStateWithLifecycle()
    val txs by vm.monthTxs.collectAsStateWithLifecycle()
    val month by vm.month.collectAsStateWithLifecycle()
    val wallets by vm.wallets.collectAsStateWithLifecycle()
    val allTxs by vm.allTxs.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()

    fun openEntry(type: String) {
        editing = null
        entryType = type
        entryOpen = true
    }

    androidx.compose.runtime.LaunchedEffect(startAction) {
        if (startAction == "expense" || startAction == "income") openEntry(startAction)
    }

    BackHandler(enabled = smsOpen) { smsOpen = false }
    BackHandler(enabled = goalsOpen) { goalsOpen = false }
    BackHandler(enabled = walletsOpen) { walletsOpen = false }
    BackHandler(enabled = !walletsOpen && tab != 0) { tab = 0 }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MasareefTheme(dark = dark) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbar) },
                floatingActionButton = {
                    if (tab == 0) {
                        ExtendedFloatingActionButton(
                            onClick = { openEntry("expense") },
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text("مصروف") }
                        )
                    }
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = tab == 0,
                            onClick = { tab = 0 },
                            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                            label = { Text("الرئيسية") }
                        )
                        NavigationBarItem(
                            selected = tab == 1,
                            onClick = { tab = 1 },
                            icon = { Icon(Icons.Filled.List, contentDescription = null) },
                            label = { Text("الحركات") }
                        )
                        NavigationBarItem(
                            selected = tab == 2,
                            onClick = { tab = 2 },
                            icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                            label = { Text("التقارير") }
                        )
                        NavigationBarItem(
                            selected = tab == 3,
                            onClick = { tab = 3 },
                            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            label = { Text("الإعدادات") }
                        )
                    }
                }
            ) { pad ->
                Box(Modifier.padding(pad)) {
                    if (smsOpen) {
                        SmsScreen(
                            onBack = { smsOpen = false },
                            onSave = { parsed, msg ->
                                smsPrefill = parsed.amount to (parsed.merchant.ifBlank { msg.address })
                                entryType = parsed.type.ifBlank { "expense" }
                                editing = null
                                entryOpen = true
                                smsOpen = false
                            }
                        )
                        return@Scaffold
                    }
                    if (goalsOpen) {
                        GoalsScreen(vm = vm, goals = goals, walletId = wallets.firstOrNull()?.id ?: "", onBack = { goalsOpen = false })
                        return@Scaffold
                    }
                    if (walletsOpen) {
                        WalletsScreen(
                            vm = vm,
                            wallets = wallets,
                            allTxs = allTxs,
                            onBack = { walletsOpen = false }
                        )
                        return@Scaffold
                    }
                    when (tab) {
                        0 -> HomeScreen(
                            vm = vm,
                            cats = cats,
                            txs = txs,
                            month = month,
                            onOpenEntry = { openEntry("expense") },
                            onEdit = { tx -> editing = tx; entryOpen = true }
                        )
                        1 -> TxsScreen(
                            vm = vm,
                            cats = cats,
                            txs = txs,
                            month = month,
                            onEdit = { tx -> editing = tx; entryOpen = true },
                            onDeleted = { tx ->
                                scope.launch {
                                    val r = snackbar.showSnackbar("اتمسحت", actionLabel = "تراجع", withDismissAction = false)
                                    if (r == androidx.compose.material3.SnackbarResult.ActionPerformed) vm.restoreTx(tx)
                                }
                            }
                        )
                        2 -> ReportsScreen(cats = cats, txs = txs, allTxs = allTxs, month = month)
                        else -> SettingsScreen(
                            vm = vm,
                            dark = dark,
                            onToggleTheme = onToggleTheme,
                            onClear = { vm.clearAll() },
                            onOpenWallets = { walletsOpen = true },
                            walletCount = wallets.size,
                            onOpenGoals = { goalsOpen = true },
                            goalCount = goals.size,
                            onOpenSms = { smsOpen = true }
                        )
                    }
                }
            }

            if (entryOpen) {
                EntrySheet(
                    vm = vm,
                    cats = cats,
                    wallets = wallets,
                    editing = editing,
                    initialType = entryType,
                    prefillAmount = smsPrefill?.first ?: 0.0,
                    prefillNote = smsPrefill?.second ?: "",
                    onDismiss = { entryOpen = false; editing = null },
                    onSaved = { entryOpen = false; editing = null }
                )
            }
        }
    }
}
