package com.example.a220997_aqil_sirnelson_project2

import android.app.Application
import com.example.a220997_aqil_sirnelson_project2.data.AppContainer
import com.example.a220997_aqil_sirnelson_project2.data.AppDataContainer

class ReportApplication : Application() {

    /**
     * AppContainer instance used by the rest of classes to obtain dependencies
     */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}