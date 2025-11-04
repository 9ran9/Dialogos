package com.example.dialogos.logic.cache

import android.util.Log
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.room.SceneTopicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow


//负责处理聊天界面从数据库获取数据的缓存优化
//数据流向：room->cache->viewmodel->view
object SceneRepository{

    private val TAG = "SceneRepository"
    private val isDebug = true

    private val messageCacheManager: MessageCacheManager = MessageCacheManager
    private val aiCharacterCacheManager: AICharacterCacheManager = AICharacterCacheManager

    /**
     * 获取消息（使用缓存）
     */
    suspend fun getMessages(sceneId: String): List<Message> {
        // 先尝试缓存
        messageCacheManager.getMessages(sceneId)?.let { 
            if (isDebug){
                Log.d(TAG, "getMessages: 从缓存获取")
            }
            return it 
        }

        // 缓存未命中，从数据库拿初数据，不建立flow通道
        val messages = SceneTopicRepository.getMessagesBySceneId(sceneId).first()
        if (isDebug){
            Log.d(TAG, "getMessages: 数据库获取")
        }

        // 放入缓存
        messageCacheManager.putMessages(sceneId, messages)

        return messages
    }

    /**
     * 观察消息（自动更新缓存）
     */
    fun observeMessages(sceneId: String): Flow<List<Message>> = flow {
        // 先发射缓存中的数据（如果有）
        messageCacheManager.getMessages(sceneId)?.let {
            if (isDebug){
                Log.d(TAG, "observeMessages: 发射缓存")
            }
            emit(it)
        }
        // 然后观察数据库变化
        SceneTopicRepository.getMessagesBySceneId(sceneId)
            .cancellable()
            .collect { messages ->
            // 更新缓存
            messageCacheManager.updateMessages(sceneId, messages)
            if (isDebug){
                Log.d(TAG, "observeMessages: 数据库变化")
            }
            emit(messages)
        }
    }

    /**
     * 添加消息（更新缓存）
     */
    suspend fun addMessage(sceneId: String, message: Message) {
        // 保存到数据库
        SceneTopicRepository.addMessage(message)

        // 更新缓存（追加模式）
        messageCacheManager.appendMessage(sceneId, message)
    }

    /**
     * 获取AI角色（使用缓存）
     */
    suspend fun getAICharacters(sceneId: String): List<AICharacter> {
        // 先尝试缓存
        aiCharacterCacheManager.getAICharacters(sceneId)?.let { return it }

        // 缓存未命中，从数据库加载
        val characters = SceneTopicRepository.getSceneParticipantsBySceneId(sceneId)

        // 放入缓存
        aiCharacterCacheManager.putAICharacters(sceneId, characters)

        return characters
    }

    /**
     * 观察AI角色（自动更新缓存，待实现）
     */
    fun observeAICharacters(sceneId: String): Flow<List<AICharacter>> = flow {
        // 先发射缓存中的数据（如果有）
        aiCharacterCacheManager.getAICharacters(sceneId)?.let { emit(it) }

        //TODO:然后观察数据库变化,数据库层没实现,就直接访问数据库获取数据
        val characters = SceneTopicRepository.getSceneParticipantsBySceneId(sceneId)
        emit(characters)
    }

    /**
     * 添加AI角色（更新缓存）
     */
    suspend fun addAICharacters(sceneId: String, characters: List<AICharacter>) {
        // 保存到数据库
        SceneTopicRepository.addAICharacter(characters)

        // 更新缓存
        aiCharacterCacheManager.putAICharacters(sceneId, characters)
    }

    /**
     * 清理指定场景的所有缓存
     */
    suspend fun clearSceneCache(sceneId: String) {
        messageCacheManager.clearMessageCache(sceneId)
        aiCharacterCacheManager.clearAICharacterCache(sceneId)
    }
}