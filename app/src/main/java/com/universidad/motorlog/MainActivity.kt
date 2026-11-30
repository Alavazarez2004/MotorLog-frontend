package com.universidad.motorlog

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import com.universidad.motorlog.navigation.AppNavigation
import com.universidad.motorlog.ui.theme.MotorLogTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MotorLogTheme {
                AppNavigation()
            }
        }
    }
}