package com.example.dialogos.ui.chat

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dialogos.databinding.ItemMessageBotBinding
import com.example.dialogos.databinding.ItemMessageUserBinding
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.MessageType


class MessagesAdapter : ListAdapter<Message, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int {
        val message = getItem(position)
        /*
        //直接when,但是这里其实只有两种类型，所以可以直接用if-else
        return when (message.type) {
            MessageType.SYSTEM ->VIEW_TYPE_SYSTEM
            MessageType.USER -> VIEW_TYPE_USER
            MessageType.AI -> VIEW_TYPE_AI
        }
         */
        return if (message.type == MessageType.USER){
            VIEW_TYPE_USER
        }else{
            VIEW_TYPE_AI
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_USER -> {
                val binding = ItemMessageUserBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                UserMessageViewHolder(binding)
            }
            VIEW_TYPE_AI -> {
                val binding = ItemMessageBotBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                BotMessageViewHolder(binding)
            }
            else -> {
                Log.d(TAG, "检查message类型")
                throw IllegalArgumentException("Unknown view type:$viewType")
            }
        }

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        when (holder) {
            is UserMessageViewHolder -> {
                holder.bind(message)
            }
            is BotMessageViewHolder -> {
                holder.bind(message)
            }
        }
    }

    inner class UserMessageViewHolder(
        private val binding: ItemMessageUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        //绑定data
        fun bind(message: Message) {
            binding.message = message
            binding.executePendingBindings()//立刻刷新UI
        }
    }
    inner class BotMessageViewHolder(
        private val binding: ItemMessageBotBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: Message) {
            binding.message = message
            binding.executePendingBindings()
        }
    }

    /**
     * ListAdapter提供submitList方法，自动对比新旧列表，局部精准更新UI，附带自动实现动画效果。
     * 对于聊天而言，也可以直接局部更新最后一个消息，但是使用ListAdapter方便些吧。
     */
    fun addMessage(message: Message) {
        submitList(currentList + message)
    }


    //对比id和内容，判断是否相同
    //然后重新绑定数据，局部刷新UI
    companion object DiffCallback : DiffUtil.ItemCallback<Message>() {

        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.id == newItem.id
        }

        //直接比较具体内容，加快判定速度
        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.content == newItem.content
        }

        //补一下常量
        private const val VIEW_TYPE_SYSTEM = 0
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_AI = 2
        private const val TAG = "MessagesAdapter"
        private const val IsDebug = true
    }


}