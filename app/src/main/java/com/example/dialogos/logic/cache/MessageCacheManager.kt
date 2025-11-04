package com.example.dialogos.logic.cache

import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.Scene
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock



/**
 * 场景缓存管理器,实现 LRU 缓存策略，辅助 SceneRepository 实现缓存功能
 */

object MessageCacheManager {

    // 使用 LinkedHashMap 实现 LRU 缓存
    private val messageCache = LinkedHashMap<String, MessageCache>(
        CacheConfig.MAX_MESSAGE_CACHE_SIZE, 0.75f, true // accessOrder = true 实现 LRU
    )

    // 缓存锁，确保线程安全
    private val cacheLock = Mutex()

    /**
     * 从缓存获取消息数据
     */
    suspend fun getMessages(sceneId: String): List<Message>? {
        return cacheLock.withLock {
            messageCache[sceneId]?.let { cache ->
                // 更新访问时间和计数
                cache.lastAccessed = System.currentTimeMillis()
                cache.accessCount++
                cache.messages
            }
        }
    }

    /**
     * 将消息数据放入缓存
     */
    suspend fun putMessages(sceneId: String, messages: List<Message>) {
        cacheLock.withLock {
            // 如果缓存已满，移除最久未使用的
            if (messageCache.size >= CacheConfig.MAX_MESSAGE_CACHE_SIZE && !messageCache.containsKey(sceneId)) {
                removeLeastRecentlyUsed()
            }

            messageCache[sceneId] = MessageCache(
                messages = messages,
                lastAccessed = System.currentTimeMillis(),
                accessCount = 1
            )
        }
    }

    /**
     * 更新缓存中的消息数据（追加新消息）
     */
    suspend fun appendMessage(sceneId: String, newMessage: Message) {
        cacheLock.withLock {
            messageCache[sceneId]?.let { cache ->
                val updatedMessages = cache.messages + newMessage
                messageCache[sceneId] = cache.copy(
                    messages = updatedMessages,
                    lastAccessed = System.currentTimeMillis()
                )
            }
        }
    }

    /**
     * 批量更新消息
     */
    suspend fun updateMessages(sceneId: String, messages: List<Message>) {
        cacheLock.withLock {
            messageCache[sceneId]?.let { cache ->
                messageCache[sceneId] = cache.copy(
                    messages = messages,
                    lastAccessed = System.currentTimeMillis()
                )
            }
        }
    }

    /**
     * 移除最久未使用的缓存项
     */
    private fun removeLeastRecentlyUsed() {
        val lruEntry = messageCache.entries.firstOrNull()
        lruEntry?.let { messageCache.remove(it.key) }
    }

    /**
     * 清理过期缓存
     */
    suspend fun cleanupExpiredCache() {
        cacheLock.withLock {
            val currentTime = System.currentTimeMillis()
            val expiredKeys = messageCache.entries
                .filter { currentTime - it.value.lastAccessed > CacheConfig.CACHE_EXPIRY_TIME }
                .map { it.key }

            expiredKeys.forEach { messageCache.remove(it) }
        }
    }

    /**
     * 清除指定场景的消息缓存
     */
    suspend fun clearMessageCache(sceneId: String) {
        cacheLock.withLock {
            messageCache.remove(sceneId)
        }
    }

    /**
     * 清除所有消息缓存
     */
    suspend fun clearAllMessageCache() {
        cacheLock.withLock {
            messageCache.clear()
        }
    }

    /**
     * 获取缓存统计信息（用于调试）
     */
    fun getCacheStats(): String {
        return "缓存消息场景数: ${messageCache.size}, 缓存键: ${messageCache.keys}"
    }
}