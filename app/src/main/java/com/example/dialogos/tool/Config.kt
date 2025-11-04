package com.example.dialogos.tool

import java.io.File
import java.util.Properties

//解析本地配置文件local.properties
//主要是为了获取deepseek.api.key之类的值
object Config {
    private val properties = Properties().apply {
        val localProperties = File("local.properties")
        if (localProperties.exists()) {
            load(localProperties.inputStream())
        }
    }

    val deepSeekApiKey: String
        get() = "sk-550ad6a7a50a4db295e56807da7a35c3"

}