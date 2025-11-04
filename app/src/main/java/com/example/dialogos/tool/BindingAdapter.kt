package com.example.dialogos.tool

import android.view.View
import androidx.databinding.BindingAdapter

object BindingAdapters {

    @JvmStatic
    @BindingAdapter("layoutGravity")
    fun setLayoutGravity(view: View, gravity: Int) {
        //在这里进行布局参数的设置
        val layoutParams = view.layoutParams
        when (layoutParams) {
            //视图父类的类型
            is android.widget.FrameLayout.LayoutParams -> {
                layoutParams.gravity = gravity
                view.layoutParams = layoutParams
            }
            is android.widget.LinearLayout.LayoutParams -> {
                layoutParams.gravity = gravity
                view.layoutParams = layoutParams
            }
        }
    }
}