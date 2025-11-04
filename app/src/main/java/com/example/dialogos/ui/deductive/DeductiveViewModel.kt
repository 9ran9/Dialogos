package com.example.dialogos.ui.deductive

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.SceneTopic
import com.example.dialogos.logic.room.SceneTopicRepository
import com.example.dialogos.tool.Event
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * 一个不大不小的坑：在使用liveData的时候，对外是不提供set方法的
 * 但是绑定databinding时却需要双向数据绑定，所以需要迂回一下借用方法来完成一起使用。
 */

class DeductiveViewModel : ViewModel() {

    private val TAG = "DeductiveViewModel"

    //UI状态，一个简单的状态过渡，被写得太复杂了。
    private val _uiState = MutableLiveData<UIState>(UIState.Empty)
    val uiState : MutableLiveData<UIState> get() = _uiState

    //存储当前的AI角色列表
    private val _aiCharacters = MutableLiveData<List<AICharacter>>(emptyList())
    val aiCharacters:LiveData<List<AICharacter>> get() = _aiCharacters

    //场景主题存储
    private val _sceneTopic = MutableLiveData<String>("")
    val sceneTopic: LiveData<String> get() = _sceneTopic
    var sceneTopicData: String?
        get() = _sceneTopic.value
        set(value) {
            _sceneTopic.value = value
            Log.d(TAG, "sceneTopicData: $value")
        }

    //用于按钮显示，直接监听场景主题和AI角色列表
    private val _canStarScene = MediatorLiveData<Boolean>().apply {
        value = false
        addSource(_sceneTopic){
            val hasCharacters = !_aiCharacters.value.isNullOrEmpty()
            value = hasCharacters && !_sceneTopic.value.isNullOrBlank()
        }
        addSource(_aiCharacters){
            val hasCharacters = !_aiCharacters.value.isNullOrEmpty()
            value = hasCharacters && !_sceneTopic.value.isNullOrBlank()
        }
    }
    val canStarScene: LiveData<Boolean> = _canStarScene

    fun onSceneTopicChanged(topic: String) {
        _sceneTopic.value = topic
        _canStarScene.value = topic.isNotBlank() && _aiCharacters.value.isNullOrEmpty()
    }

    //添加AI角色
    fun addCharacter(character: AICharacter):Boolean {
        val currentList = _aiCharacters.value ?: emptyList()
        //做一个限制，最多只能有两个AI角色
        if (currentList.size < 2) {
            _aiCharacters.value = currentList + character
            return true
        }
        //TODO: 不如直接在场景页面限制
        //TODO: 这里可以弹出一个对话框，告诉用户已经达到最大数量
        //TODO: 需要去碎片那边实现,VM不方便拿context.
        return false
    }

    //移除AI角色
    fun removeCharacter(character: AICharacter) {
        val currentList = _aiCharacters.value ?: emptyList()
        _aiCharacters.value = currentList - character //集合相减
    }

    //TODO:处理数据库存储，
    fun startNewScene(): SceneTopic? {
        val topic = _sceneTopic.value ?: ""
        val characters = _aiCharacters.value ?: emptyList()
        if (characters.isNotEmpty() && topic.isNotBlank()) {
            val sceneTopic = SceneTopic(content = topic)
            viewModelScope.launch(Dispatchers.IO) {
                //需要确保sceneTopic先插入，外键约束
                SceneTopicRepository.addSceneTopic(sceneTopic)

                val aiCharacters : MutableList<AICharacter> = mutableListOf()
                for (character in characters) {
                    val aiCharacter = AICharacter(
                        id = character.id,
                        name = character.name,
                        description = character.description,
                        systemPrompt = character.systemPrompt,
                        avatarColor = character.avatarColor,
                        sceneId = sceneTopic.id
                    )
                    aiCharacters.add(aiCharacter)
                }
                //小错误，直接让我舍弃了Scene
                SceneTopicRepository.addAICharacter(aiCharacters)
            }
            return sceneTopic
        }
        return null
    }
    fun startCreate(){
        _uiState.value = UIState.ReadyToStart
    }


    //编辑AI角色
    private val _navigateToEditCharacter = MutableLiveData<Event<AICharacter?>>()
    val navigateToEditCharacter: LiveData<Event<AICharacter?>> = _navigateToEditCharacter

    fun editCharacter(character: AICharacter) {
        _navigateToEditCharacter.value = character.let(::Event)
    }

    //重置场景，返回到初始状态
    fun resetToSetup() {
        _uiState.value = UIState.Empty
    }


    //密封类是有穷的、确定的状态。
    //因为其内的类型不一致，所以使用时注意声明为父类。
    sealed class UIState {
        data object Empty : UIState()
        data object ReadyToStart : UIState()
        data object Chat : UIState()
    }
    //状态转化，用于databinding绑定
    val isEmptyState: LiveData<Boolean> = _uiState.map { it == UIState.Empty }
    val isReadyToStartState: LiveData<Boolean> = _uiState.map { it == UIState.ReadyToStart }
    val isChatState: LiveData<Boolean> = _uiState.map { it == UIState.Chat }

}



