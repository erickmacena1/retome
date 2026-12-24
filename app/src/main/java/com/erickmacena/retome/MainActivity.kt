package com.erickmacena.retome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.erickmacena.retome.ui.theme.RetomeTheme
import com.erickmacena.retome.ui.theme.RetomeTipografia

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RetomeApp()
        }
    }
}

@Composable
fun RetomeApp() {
    RetomeTheme {
        val cores = com.erickmacena.retome.ui.theme.RetomeTheme.cores
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = cores.bg,
            contentColor = cores.text,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = "Retome", style = RetomeTipografia.hero)
            }
        }
    }
}
