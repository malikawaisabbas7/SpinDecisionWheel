package com.example.spindecisionwheel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.spindecisionwheel.data.DataStoreWheelRepository
import com.example.spindecisionwheel.data.WheelRepository
import com.example.spindecisionwheel.ui.editor.WheelEditorViewModel
import com.example.spindecisionwheel.ui.home.HomeViewModel
import com.example.spindecisionwheel.ui.wheel.WheelViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val Context.wheelStore by preferencesDataStore("decision_wheels")

class SpinDecisionWheelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SpinDecisionWheelApplication)
            modules(module {
                single { androidContext().wheelStore }
                single<WheelRepository> { DataStoreWheelRepository(get()) }
                viewModelOf(::HomeViewModel)
                viewModelOf(::WheelEditorViewModel)
                viewModelOf(::WheelViewModel)
            })
        }
    }
}
