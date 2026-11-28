package com.example.bookbuddy

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.bookbuddy.ui.MainScreen
import com.example.bookbuddy.ui.theme.BookBuddyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("bookbuddy_prefs", Context.MODE_PRIVATE)
        val initialDarkTheme = prefs.getBoolean("is_dark_theme", false)

        setContent {
            var isDarkTheme by remember { mutableStateOf(initialDarkTheme) }

            BookBuddyTheme(darkTheme = isDarkTheme) {
                MainScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        val newDark = !isDarkTheme
                        isDarkTheme = newDark
                        prefs.edit().putBoolean("is_dark_theme", newDark).apply()
                    }
                )
            }
        }
    }
}
