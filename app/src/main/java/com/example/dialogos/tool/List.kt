package com.example.dialogos.tool

// 使用
//val secondLastMessage = messages.secondLastOrNull()

// 定义扩展函数
fun <T> List<T>.secondLastOrNull(): T? {
    return if (size >= 2) this[size - 2] else null
}

fun <T> List<T>.secondLast(): T {
    if (size < 2) throw NoSuchElementException("List has less than 2 elements")
    return this[size - 2]
}

