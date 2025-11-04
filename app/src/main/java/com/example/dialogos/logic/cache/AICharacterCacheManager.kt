package com.example.dialogos.logic.cache

import com.example.dialogos.logic.model.AICharacter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock



object AICharacterCacheManager {

    // 使用 LinkedHashMap 实现 LRU 缓存
    private val characterCache = LinkedHashMap<String, AICharacterCache>(
        CacheConfig.MAX_CHARACTER_CACHE_SIZE, 0.75f, true // accessOrder = true 实现 LRU
    )

    // 缓存锁，确保线程安全
    private val cacheLock = Mutex()

    /**
     * 从缓存获取AI角色数据
     */
    suspend fun getAICharacters(sceneId: String): List<AICharacter>? {
        return cacheLock.withLock {
            characterCache[sceneId]?.let { cache ->
                // 更新访问时间和计数
                cache.lastAccessed = System.currentTimeMillis()
                cache.accessCount++
                cache.characters
            }
        }
    }

    /**
     * 将AI角色数据放入缓存
     */
    suspend fun putAICharacters(sceneId: String, characters: List<AICharacter>) {
        cacheLock.withLock {
            // 如果缓存已满，移除最久未使用的
            if (characterCache.size >= CacheConfig.MAX_CHARACTER_CACHE_SIZE && !characterCache.containsKey(sceneId)) {
                removeLeastRecentlyUsed()
            }

            characterCache[sceneId] = AICharacterCache(
                characters = characters,
                lastAccessed = System.currentTimeMillis(),
                accessCount = 1
            )
        }
    }

    /**
     * 更新缓存中的AI角色数据
     */
    suspend fun updateAICharacters(sceneId: String, characters: List<AICharacter>) {
        cacheLock.withLock {
            characterCache[sceneId]?.let { cache ->
                characterCache[sceneId] = cache.copy(
                    characters = characters,
                    lastAccessed = System.currentTimeMillis()
                )
            }
        }
    }

    /**
     * 添加单个AI角色到缓存
     */
    suspend fun addAICharacter(sceneId: String, character: AICharacter) {
        cacheLock.withLock {
            characterCache[sceneId]?.let { cache ->
                val updatedCharacters = cache.characters + character
                characterCache[sceneId] = cache.copy(
                    characters = updatedCharacters,
                    lastAccessed = System.currentTimeMillis()
                )
            }
        }
    }

    /**
     * 移除最久未使用的缓存项
     */
    private fun removeLeastRecentlyUsed() {
        val lruEntry = characterCache.entries.firstOrNull()
        lruEntry?.let { characterCache.remove(it.key) }
    }

    /**
     * 清理过期缓存
     */
    suspend fun cleanupExpiredCache() {
        cacheLock.withLock {
            val currentTime = System.currentTimeMillis()
            val expiredKeys = characterCache.entries
                .filter { currentTime - it.value.lastAccessed > CacheConfig.CACHE_EXPIRY_TIME }
                .map { it.key }

            expiredKeys.forEach { characterCache.remove(it) }
        }
    }

    /**
     * 清除指定场景的AI角色缓存
     */
    suspend fun clearAICharacterCache(sceneId: String) {
        cacheLock.withLock {
            characterCache.remove(sceneId)
        }
    }

    /**
     * 清除所有AI角色缓存
     */
    suspend fun clearAllAICharacterCache() {
        cacheLock.withLock {
            characterCache.clear()
        }
    }

    /**
     * 获取缓存统计信息（用于调试）
     */
    fun getCacheStats(): String {
        return "缓存AI角色场景数: ${characterCache.size}, 缓存键: ${characterCache.keys}"
    }
}