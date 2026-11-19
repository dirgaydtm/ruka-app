package com.example.ruka

import android.app.Application
import com.example.ruka.core.di.AppContainer

class RukaApplication : Application() {
    val container = AppContainer()
}
