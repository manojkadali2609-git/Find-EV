package com.example

import android.os.Bundle
import android.os.Looper
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.data.catalog.GlobalEvCatalog
import com.example.data.firebase.configureAppCheck
import com.example.ui.VoltSpecApp
import com.example.ui.theme.VoltSpecTheme
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      val msg = "CRASH ON ${thread.name}:\n\n${throwable.stackTraceToString()}"
      if (Looper.myLooper() == Looper.getMainLooper()) {
        val tv = TextView(this).apply {
          text = msg
          textSize = 12f
          setPadding(40, 100, 40, 40)
          setTextIsSelectable(true)
        }
        setContentView(ScrollView(this).apply { addView(tv) })
        Looper.loop()
      } else {
        runOnUiThread {
          val tv = TextView(this).apply {
            text = msg
            textSize = 12f
            setPadding(40, 100, 40, 40)
            setTextIsSelectable(true)
          }
          setContentView(ScrollView(this).apply { addView(tv) })
        }
      }
    }
    super.onCreate(savedInstanceState)
    try {
      FirebaseApp.initializeApp(this)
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
