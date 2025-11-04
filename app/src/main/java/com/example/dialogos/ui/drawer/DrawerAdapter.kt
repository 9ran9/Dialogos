package com.example.dialogos.ui.drawer

import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dialogos.R
import com.example.dialogos.databinding.ItemDrawerBinding
import com.example.dialogos.logic.model.SceneTopic

class DrawerAdapter(
    //把函数当变量传，相当于对外提供了一个函数接口
    private val onSceneClick: (SceneTopic) -> Unit,
    private val onMenuItemClick: (theme: SceneTopic, item: MenuItem) -> Unit
) : ListAdapter<SceneTopic, DrawerAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DrawerAdapter.ViewHolder {
        val binding = ItemDrawerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DrawerAdapter.ViewHolder, position: Int) {
        val message = getItem(position)
        holder.bind(message)
        holder.itemView.setOnClickListener { onSceneClick(message) }
    }

    inner class ViewHolder(
        private val binding: ItemDrawerBinding
    ):RecyclerView.ViewHolder(binding.root) {
        fun bind(scene: SceneTopic) {
            binding.tvSceneTheme.text = scene.content
            //长按监听：
            binding.root.setOnLongClickListener {
                //对外提供了一个函数接口，在这里调用，外面来实现具体逻辑。
                showPopupMenu(scene,it)
                Log.d(TAG, "bind: 长按")
                true
            }
        }

        //长按弹出菜单
        private fun showPopupMenu(scene: SceneTopic, anchor: View) {
            val popupMenu = PopupMenu(anchor.context, anchor)
            popupMenu.menuInflater.inflate(R.menu.menu_scene_topic, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener {
                onMenuItemClick(scene, it)
                true
            }
            //显示菜单,不要忘了show()
            popupMenu.show()
        }

    }




    fun updateScenes(scenes: List<SceneTopic>) {
        submitList(scenes)
        Log.d(TAG, "updateScenes: 数据刷新")
    }


    companion object DiffCallback : DiffUtil.ItemCallback<SceneTopic>() {
        override fun areItemsTheSame(oldItem: SceneTopic, newItem: SceneTopic): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: SceneTopic, newItem: SceneTopic): Boolean {
            return oldItem == newItem
        }
        private const val TAG = "DrawerAdapter"
    }

}