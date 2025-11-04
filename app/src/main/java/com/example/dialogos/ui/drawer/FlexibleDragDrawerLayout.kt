package com.example.dialogos.ui.drawer

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewConfiguration
import androidx.customview.widget.ViewDragHelper
import androidx.drawerlayout.widget.DrawerLayout
import com.example.dialogos.R

/**
 * 直接继承 DrawerLayout 并反射ViewDragHelper的setEdgeSize方法来实现，
 * 提供边缘，半屏，全屏三种拦截模式。
 * 默认边缘拦截宽度为100 dp，输入0则关闭拦截功能，和 DrawerLayout 一样。
 */
class FlexibleDragDrawerLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : DrawerLayout(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "FlexibleDragDrawerLayout"
        private const val DEFAULT_EDGE_WIDTH_DP = 100
    }

    enum class InterceptMode {
        EDGE, HALF_SCREEN, FULL_SCREEN
    }

    private var interceptMode = InterceptMode.EDGE
    private var debugEnabled = false
    private var leftDragger: ViewDragHelper?  = null
    private var isInitDragger = false

    //处理长按被拦截的问题（滑动冲突？）
    private val longPressTime = ViewConfiguration.getLongPressTimeout()


    init {
        attrs?.let { parseAttributes(it) }

        //布局完成后替换回调
        post {
            replaceDragCallbacks()
        }
    }


    private fun replaceDragCallbacks() {
        try {
            val leftGravity = Gravity.START
            val rightGravity = Gravity.END

            // 替换回调
            replaceCallbackForGravity(leftGravity)
            replaceCallbackForGravity(rightGravity)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun replaceCallbackForGravity(gravity: Int) {
        try {
            // 获取 ViewDragHelper
            val dragger = when (gravity) {
                Gravity.START, Gravity.LEFT -> {
                    val leftDraggerField = DrawerLayout::class.java.getDeclaredField("mLeftDragger")
                    leftDraggerField.isAccessible = true
                    leftDraggerField.get(this) as ViewDragHelper
                }
                Gravity.END, Gravity.RIGHT -> {
                    val rightDraggerField = DrawerLayout::class.java.getDeclaredField("mRightDragger")
                    rightDraggerField.isAccessible = true
                    rightDraggerField.get(this) as ViewDragHelper
                }
                else -> return
            }

            // 获取原始 callback
            val callbackField = ViewDragHelper::class.java.getDeclaredField("mCallback")
            callbackField.isAccessible = true
            val originalCallback = callbackField.get(dragger) as ViewDragHelper.Callback

            // 创建新的 callback，重写 onEdgeTouched 方法
            val newCallback = object : ViewDragHelper.Callback() {
                override fun tryCaptureView(child: View, pointerId: Int): Boolean {
                    return originalCallback.tryCaptureView(child, pointerId)
                }

                override fun onViewCaptured(capturedChild: View, activePointerId: Int) {
                    originalCallback.onViewCaptured(capturedChild, activePointerId)
                }

                override fun onViewDragStateChanged(state: Int) {
                    originalCallback.onViewDragStateChanged(state)
                }

                override fun onViewPositionChanged(
                    changedView: View,
                    left: Int,
                    top: Int,
                    dx: Int,
                    dy: Int
                ) {
                    originalCallback.onViewPositionChanged(changedView, left, top, dx, dy)
                }

                override fun onViewReleased(releasedChild: View, xvel: Float, yvel: Float) {
                    originalCallback.onViewReleased(releasedChild, xvel, yvel)
                }

                override fun getViewHorizontalDragRange(child: View): Int {
                    return originalCallback.getViewHorizontalDragRange(child)
                }

                override fun getViewVerticalDragRange(child: View): Int {
                    return originalCallback.getViewVerticalDragRange(child)
                }

                override fun clampViewPositionHorizontal(child: View, left: Int, dx: Int): Int {
                    return originalCallback.clampViewPositionHorizontal(child, left, dx)
                }

                override fun clampViewPositionVertical(child: View, top: Int, dy: Int): Int {
                    return originalCallback.clampViewPositionVertical(child, top, dy)
                }

                override fun onEdgeTouched(edgeFlags: Int, pointerId: Int) {
                    // 关键：空实现，不调用原始方法
                    // 这样就不会触发 mPeekRunnable
                    // 不调用: originalCallback.onEdgeTouched(edgeFlags, pointerId)
                }

                override fun onEdgeDragStarted(edgeFlags: Int, pointerId: Int) {
                    originalCallback.onEdgeDragStarted(edgeFlags, pointerId)
                }

                override fun onEdgeLock(edgeFlags: Int): Boolean {
                    return originalCallback.onEdgeLock(edgeFlags)
                }
            }

            // 替换 callback
            callbackField.set(dragger, newCallback)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        setViewDragHelperEdgeSize()
        debugDrawerState("onLayout")
    }



    private fun parseAttributes(attrs: AttributeSet) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.FlexibleDragDrawerLayout)

        interceptMode = when (typedArray.getInt(R.styleable.FlexibleDragDrawerLayout_interceptMode, 0)) {
            1 -> InterceptMode.HALF_SCREEN
            2 -> InterceptMode.FULL_SCREEN
            else -> InterceptMode.EDGE
        }

        debugEnabled = typedArray.getBoolean(
            R.styleable.FlexibleDragDrawerLayout_debugEnabled,
            false
        )

        typedArray.recycle()
    }


    private fun calculateEdgeSize(): Int {
        return when (interceptMode) {
            InterceptMode.EDGE -> DEFAULT_EDGE_WIDTH_DP.dpToPx()
            InterceptMode.HALF_SCREEN -> width / 2
            InterceptMode.FULL_SCREEN -> width
        }
    }

    private fun setViewDragHelperEdgeSize() {
        try {
            if (!isInitDragger) {
                try {
                    val draggerField = DrawerLayout::class.java.getDeclaredField("mLeftDragger")
                    draggerField.isAccessible = true
                    leftDragger = draggerField.get(this) as ViewDragHelper

                    isInitDragger = true
                }catch (e: Exception){
                    Log.e("FlexibleDrag", "反射失败", e)
                }
            }
            val edgeSize = calculateEdgeSize()
            leftDragger?.edgeSize = edgeSize
        } catch (e: Exception) {
            try {
                val edgeSize = calculateEdgeSize()
                //如果失败，则尝试直接拿到mEdgeSize属性
                val edgeSizeField = ViewDragHelper::class.java.getDeclaredField("mEdgeSize")
                edgeSizeField.isAccessible = true
                //然后设置边缘大小，相当于：dragger.mEdgeSize = edgeSize
                edgeSizeField.setInt(leftDragger, edgeSize)
            } catch (e2: Exception) {
                Log.e("FlexibleDrag", "设置边缘大小失败", e2)
            }
        }
    }


    fun setInterceptMode(mode: InterceptMode = InterceptMode.EDGE) {
        interceptMode = mode
        setViewDragHelperEdgeSize()
    }

    fun setDebugEnabled(enabled: Boolean) {
        debugEnabled = enabled
    }

    private fun debugDrawerState(from: String = "") {
        if (!debugEnabled) return

        try {
            val edgeSizeField = ViewDragHelper::class.java.getDeclaredField("mEdgeSize")
            edgeSizeField.isAccessible = true
            val currentEdgeSize = edgeSizeField.getInt(leftDragger)

            Log.d("FlexibleDrag", """
            |=== Drawer 状态调试 ===
            |from: $from
            |当前模式: $interceptMode
            |计算边缘大小: ${calculateEdgeSize()}
            |实际边缘大小: $currentEdgeSize
            |DrawerLayout 宽度: $width
            |leftDragger 是否为空: ${leftDragger == null}
        """.trimMargin())

        } catch (e: Exception) {
            Log.e("FlexibleDrag", "调试状态失败", e)
        }
    }

    private fun Int.dpToPx(): Int = (this * resources.displayMetrics.density).toInt()

    //让外部可以添加DrawerListener
    override fun addDrawerListener(drawerListener:DrawerListener) {
        super.addDrawerListener(drawerListener)
    }
}