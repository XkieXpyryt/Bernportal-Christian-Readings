package com.bernportal.christianreadings

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.bernportal.christianreadings.ui.AppRoot
import com.bernportal.christianreadings.ui.AppVm
import com.bernportal.christianreadings.ui.BernTheme
import com.bernportal.christianreadings.util.Reminders

class BernApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Reminders.channel(this)
    }
}

class MainActivity : ComponentActivity() {
    private val vm: AppVm by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BernTheme { AppRoot(vm) } }
    }
}
