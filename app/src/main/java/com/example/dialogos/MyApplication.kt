package com.example.dialogos

import android.app.Application
import android.content.Context




class MyApplication : Application() {
    //高内聚，按功能分包，模块化构造

    companion object {

        lateinit var context: Context
    }
    override fun onCreate() {
        super.onCreate()
        context = applicationContext
    }

}