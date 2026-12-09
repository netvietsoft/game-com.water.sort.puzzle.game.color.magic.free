package com.nextai.global.watersort

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nextai.global.watersort.ui.WaterSortComposeApp

/**
 * NextAI Water Sort Magic Suite — Main Entry Activity
 * Package: com.nextai.global.watersort
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WaterSortComposeApp()
        }
    }
}
