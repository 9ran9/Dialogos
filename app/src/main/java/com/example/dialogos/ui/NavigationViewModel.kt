package com.example.dialogos.ui

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dialogos.logic.model.Scene
import com.example.dialogos.logic.model.SceneTopic
import com.example.dialogos.tool.Event

class NavigationViewModel : ViewModel() {

    private val isDebug = true
    private val TAG = "NavigationViewModel"

    private val sceneId = MutableLiveData<String>()
    private val sharedSceneTopic = MutableLiveData<Event<SceneTopic>>()
    val sceneTopic: LiveData<Event<SceneTopic>>
        get() = sharedSceneTopic



    //存储当前场景的基本数据
    private val scene = MutableLiveData<Scene>()
    val currentScene: LiveData<Scene>
        get() = scene

    private val fragmentState = MutableLiveData<FragmentState>()
    var isHasChatFragment = false

    //activity监测导航事件，然后执行对应的切换操作
    private val _navigationEvent = MutableLiveData<Event<NavigationCommand>>()
    val navigationEvent: LiveData<Event<NavigationCommand>>
        get() = _navigationEvent

    fun NavigatedToDeductive() {
        if (fragmentState.value!= FragmentState.Deductive){
            fragmentState.value = FragmentState.Deductive
            _navigationEvent.value = Event(NavigationCommand.NavigateToDeductive)
            sceneId.value = null
        }
    }

    fun NavigatedToChat(scene: SceneTopic) {
        if (scene.id != sceneId.value){
            sharedSceneTopic.value = Event(scene)
            Log.d(TAG, "NavigatedToChat: ${sharedSceneTopic.value}")
            if (fragmentState.value!= FragmentState.Chat){
                _navigationEvent.value = Event(NavigationCommand.NavigateToChat)
            }else{
                _navigationEvent.value = Event(NavigationCommand.RefreshChat)
            }
            fragmentState.value = FragmentState.Chat
            sceneId.value = scene.id
        }
    }

}
enum class FragmentState {
    Deductive,
    Chat
}

sealed class NavigationCommand {
    object NavigateToDeductive : NavigationCommand()
    object NavigateToChat : NavigationCommand()
    object RefreshChat : NavigationCommand()
}