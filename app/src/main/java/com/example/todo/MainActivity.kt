package com.example.todo

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.todo.data.notifications.PostItOpenRequest
import com.example.todo.data.notifications.toPostItOpenRequest
import com.example.todo.ui.AppTheme
import com.example.todo.ui.main_scaffold.MainScaffold
import com.example.todo.ui.theme.ToDoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var openRequest by mutableStateOf<PostItOpenRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        if (savedInstanceState == null) openRequest = intent.toPostItOpenRequest()

        setContent {
            AppTheme(darkTheme = isSystemInDarkTheme()) {
                MainScaffold(
                    openRequest = openRequest,
                    onOpenRequestHandled = { openRequest = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.toPostItOpenRequest()?.let { openRequest = it }
    }
}
