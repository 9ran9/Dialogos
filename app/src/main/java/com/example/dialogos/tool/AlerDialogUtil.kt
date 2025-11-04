package com.example.dialogos.tool

import android.app.AlertDialog
import android.content.Context
import android.view.View
import android.view.ViewGroup


//工具类尽量都用object。
object AlerDialogUtil {

    /**可以理解为一个窗口，可以装载view,layout，然后像在activity中一有交互逻辑。
     * 如：加载layout：
     * val dialogView = layoutInflater.inflate(R.layout.video_oracle,null,false)
     * viewDialog(context,dialogView){
     *         val again = dialogView.findViewById<TextView>(R.id.again)
     *         again.setOnClickListener{
     *         videoView.seekTo(0)
     *                 videoView.start()
     *           }
     *           dismiss() //没有参数，直接是AlertDialog.dismiss
     *        }
     * }
     */

    fun viewDialog(context: Context, view: View,
                   block:(AlertDialog.()->Unit)?=null){

        //移除原有的view，避免重复添加
        if (view.parent!= null){
            (view.parent as ViewGroup).removeView(view)
        }

        //可以额外获得对话框实例,再调用apply方法
        val dialog = AlertDialog.Builder(context).create()
        dialog.apply {
            setCancelable(true)
            setView(view)
            show()
        }

        block?.let {
            dialog.block()
        }

    }

    //需要预留单block的代码，
//不然两个block一起使用会出问题
    fun hintDialog(
        context: Context, message:String = "",
        isCancelable:Boolean = true, positiveText:String = "确定",
        block:( ()->Unit )?=null){
        AlertDialog.Builder(context).apply {
            setTitle("提示")
            setMessage(message)
            setCancelable(isCancelable)
            if (block!=null){
                //对于高阶函数的封装，我们可以先把原来的用法写出来
                //再观察那些是我要封装的，那些是可以封装的。
                setPositiveButton(positiveText){dialog,_->
                    block()
                    dialog.dismiss()
                }
            }else{
                setPositiveButton(positiveText){dialog,_->
                    dialog.dismiss()
                }
            }
            show()

        }
    }

    //以方法传方法的方式来实现多样传值。
    fun hintDialog(
        context: Context, message:String = "",
        positiveText:String = "确定",isCancelable:Boolean = true,
        block:( ()->Unit )?=null,negativeText: String = "取消",
        negativeBlock: (() -> Unit)? = null)=
        hintDialog(context,message,isCancelable,
            positiveText,block,negativeText,negativeBlock)

    fun hintDialog(
        context: Context, message:String = "",
        isCancelable:Boolean = true, positiveText:String = "确定",
        block:( ()->Unit )?=null, negativeText: String = "取消",
        negativeBlock: (() -> Unit)? = null){
        AlertDialog.Builder(context).apply {
            setTitle("提示")
            setMessage(message)
            setCancelable(isCancelable)
            if (block!=null){
                //对于高阶函数的封装，我们可以先把原来的用法写出来
                //再观察那些是我要封装的，那些是可以封装的。
                setPositiveButton(positiveText){dialog,_->
                    block()
                    dialog.dismiss()
                }
            }else{
                setPositiveButton(positiveText){dialog,_->
                    dialog.dismiss()
                }
            }
            if (negativeBlock !=null){
                setNegativeButton(negativeText){dialog,_->
                    negativeBlock()
                    dialog.dismiss()
                }
            }else{
                setNegativeButton(negativeText){dialog,_->
                    dialog.dismiss()
                }
            }

            show()

        }
    }

}

