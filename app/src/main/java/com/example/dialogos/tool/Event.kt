package com.example.dialogos.tool

/**
 * 我们使用LiveData传递来导航、启动对话框时常需要用到事件。
 * 因为，当屏幕翻转时碎片会重新监听LiveData导致重复传值
 * 所以，以事件的形式在事件内部做一个值来判断是不是第一次传递
 */
class Event<out T>(private val content: T) {
    //<out T>协变表示仅输出泛型 T，不接受再输入，
    //所以可以安全的向上转型，不用担心输出时类型不匹配。

    var hasBeenHandled = false
        private set  //外部仅读取

    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            //传递过了就传null
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    //偷看内容，不计入事件处理，其实是一种灵活处理
    fun peekContent() = content


}