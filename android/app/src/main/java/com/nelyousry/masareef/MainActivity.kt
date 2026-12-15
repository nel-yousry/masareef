package com.nelyousry.masareef

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nelyousry.masareef.data.MainVm
import com.nelyousry.masareef.ui.MasareefApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("masareef", MODE_PRIVATE)

        setContent {
            var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
            MasareefApp(
                vm = viewModel<MainVm>(),
                dark = dark,
                onToggleTheme = {
                    dark = !dark
                    prefs.edit().putBoolean("dark", dark).apply()
                }
            )
        }
    }
}
