package com.example.dialogos.logic.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.SceneTopic
import kotlinx.coroutines.flow.Flow

/**
 * 其实这个Dao类与Entity没有强关联，他就是一个SQl方法集
 * 也就是说一个Dao可以放多个表的方法
 */
@Dao
interface SceneTopicDao {

    //SceneTopic操作
    @Query("SELECT * FROM SCENE_TOPICS WHERE id = :id")
    suspend fun getSceneTopicById(id: String): SceneTopic?

    @Query("SELECT * FROM SCENE_TOPICS ORDER BY created_at DESC")
    fun getAllSceneTopics(): Flow<List<SceneTopic>>

    //插入主题，如果主题已存在，则替换
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSceneTopic(sceneTopic: SceneTopic): Long

    //更新主题，默认依据id
    @Update
    suspend fun updateTheme(sceneTopic: SceneTopic)

    @Delete
    suspend fun deleteTheme(sceneTopic: SceneTopic): Int

    @Query("DELETE FROM SCENE_TOPICS")
    suspend fun deleteAllThemes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)//相同主题，则替换
    suspend fun insertThemes(themes: List<SceneTopic>)

    //AICharacter操作
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAICharacter(aiCharacter: List<AICharacter>): List<Long>

    @Query("SELECT * FROM scene_participants WHERE sceneId = :sceneId ORDER BY createdAt DESC")
    suspend fun getSceneParticipantsBySceneId(sceneId: String): List<AICharacter>

    //SceneMessage操作
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(sceneMessage: List<Message>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(sceneMessage: Message): Long

    //时间升序排列，首次会获取所有消息
    @Query("SELECT * FROM scene_messages WHERE sceneId = :sceneId ORDER BY timestamp ASC")
    fun getMessagesBySceneId(sceneId: String): Flow<List<Message>>

}