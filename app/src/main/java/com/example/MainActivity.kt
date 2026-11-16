package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.data.catalog.GlobalEvCatalog
import com.example.data.firebase.configureAppCheck
import com.example.ui.VoltSpecApp
import com.example.ui.theme.VoltSpecTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    try {
      configureAppCheck(this, intent)
    } catch (e: Exception) {
      e.printStackTrace()
    }
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    lifecycleScope.launch(Dispatchers.Default) {
      GlobalEvCatalog.defaultCatalog()
    }
    setContent {
      VoltSpecTheme {
        VoltSpecApp()
      }
    }
  }
}
