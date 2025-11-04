package com.example.dialogos.ui.drawer

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.dialogos.logic.model.SceneTopic
import com.example.dialogos.logic.room.SceneTopicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


/**
 * 考虑中间建立一个临时list,来处理缓存问题
 * 因为我可能就只是在初始时需要数据库数据，后面可以不用啊
 * 这个后面在聊天界面可以考虑，然后进行一定的迁移
 * 这里暂时可以用：点击后直接关闭侧边栏来处理，后面打开侧边栏时它会自动刷新
 */

class MainViewModel(): ViewModel() {
    companion object {
        private const val TAG = "MainViewModel"
    }

    //刷新数据触发器
    private val refreshTrigger = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    //冷流转化为热流，再直接转化为LiveData，自动更新
    val sceneTopicsList = SceneTopicRepository.getAllSceneTopics()
        .onStart { Log.d(TAG, "开始收集数据") }
        .onCompletion { Log.d(TAG, "数据收集暂停") }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(10*1000),
            emptyList()
        ).asLiveData()

    fun initRoomData() {
        viewModelScope.launch(Dispatchers.IO) {

            SceneTopicRepository.initializeDefaultThemes()
        }
    }

    //对数据库进行增删改查
    fun addTheme(sceneTopic: SceneTopic) {
        viewModelScope.launch(Dispatchers.IO) {
            SceneTopicRepository.addSceneTopic(sceneTopic)
        }
    }

    fun updateTheme(sceneTopic: SceneTopic) {
        viewModelScope.launch(Dispatchers.IO) {
            SceneTopicRepository.updateTheme(sceneTopic)
        }
        refreshTrigger.tryEmit(Unit)
    }

    fun deleteTheme(sceneTopic: SceneTopic) {
        viewModelScope.launch(Dispatchers.IO) {
            SceneTopicRepository.deleteTheme(sceneTopic)
        }
        refreshTrigger.tryEmit(Unit)
    }

}