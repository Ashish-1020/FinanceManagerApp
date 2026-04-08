package com.ashish.myexpensetracker


import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.ashish.myexpensetracker.data.local.ThemePreferences
import com.ashish.myexpensetracker.ui.navigation.AppNavigation
import com.ashish.myexpensetracker.ui.theme.MyExpenseTrackerTheme

import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themePreferences: ThemePreferences

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by themePreferences.isDarkMode.collectAsState(initial = true)
            val scope = rememberCoroutineScope()

            MyExpenseTrackerTheme(darkTheme = isDarkMode) {
                AppNavigation(
                    isDarkMode = isDarkMode,
                    onToggleTheme = {
                        scope.launch {
                            themePreferences.setDarkMode(!isDarkMode)
                        }
                    }
                )
            }


        }
    }
}
