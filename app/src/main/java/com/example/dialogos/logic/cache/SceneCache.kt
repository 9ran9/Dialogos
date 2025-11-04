package com.example.dialogos.logic.cache

import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.Scene


//分别建立消息缓存和角色缓存，脱离场景缓存，单独缓存场景信息
data class MessageCache(
    val messages: List<Message>,
    var lastAccessed: Long = System.currentTimeMillis(),
    var accessCount: Int = 1,
)

data class AICharacterCache(
    val characters: List<AICharacter>,
    var lastAccessed: Long = System.currentTimeMillis(),
    var accessCount: Int = 1,
)

// 缓存配置
// 缓存配置
object CacheConfig {
    const val MAX_MESSAGE_CACHE_SIZE = 100  // 消息缓存数量
    const val MAX_CHARACTER_CACHE_SIZE = 50  // AI角色缓存数量
    const val CACHE_EXPIRY_TIME = 30 * 60 * 1000L  // 30分钟过期
}