package com.example.dialogos.tool

//结果类，用于封装请求的结果，包括成功、失败、加载中三种状态
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}