package com.centralasia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.centralasia.app.ui.CentralAsiaRoot
import com.centralasia.app.ui.theme.CentralAsiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CentralAsiaTheme {
                CentralAsiaRoot()
            }
        }
    }
}
