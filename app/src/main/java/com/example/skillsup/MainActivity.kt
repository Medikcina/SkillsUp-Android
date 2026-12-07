package com.example.skillsup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.skillsup.data.repository.SkillsUpRepository
import com.example.skillsup.ui.navigation.AppNavigation
import com.example.skillsup.ui.theme.SkillsUpTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SkillsUpRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            SkillsUpTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}