package com.example.dialogos.logic.room
import android.annotation.SuppressLint
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.SceneTopic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * 使用这个类可以使得外部不关心room的具体实现，只需要调用它的接口方法即可
 * 比如：room有一个方法改了，那么仅需要在这里改一下方法名就可以了。外部就不用在使用的每一个地方都修改。
 */
object SceneTopicRepository {

        //SceneTopic操作
        private val sceneTopicDao = AppDatabase.getInstance().sceneTopicDao()

        suspend fun getSceneTopicById(id: String): SceneTopic? = sceneTopicDao.getSceneTopicById(id)
        fun getAllSceneTopics(): Flow<List<SceneTopic>> = sceneTopicDao.getAllSceneTopics()

        suspend fun addSceneTopic(sceneTopic: SceneTopic): Long = sceneTopicDao.insertSceneTopic(sceneTopic)

        suspend fun updateTheme(sceneTopic: SceneTopic) = sceneTopicDao.updateTheme(sceneTopic)

        suspend fun deleteTheme(sceneTopic: SceneTopic) = sceneTopicDao.deleteTheme(sceneTopic)

        suspend fun deleteAllThemes() = sceneTopicDao.deleteAllThemes()

        @SuppressLint("SuspiciousIndentation")
        suspend fun initializeDefaultThemes() {
            TestDataInitializer.initializeTestData(sceneTopicDao)
        }

        //AICharacter操作
        suspend fun addAICharacter(aiCharacter: List<AICharacter>) = sceneTopicDao.insertAICharacter(aiCharacter)

        suspend fun getSceneParticipantsBySceneId(sceneId: String): List<AICharacter> =
            sceneTopicDao.getSceneParticipantsBySceneId(sceneId)

        //Message操作
        suspend fun addMessage(sceneMessage: List<Message>) = sceneTopicDao.insertMessage(sceneMessage)

        suspend fun addMessage(sceneMessage: Message) = sceneTopicDao.insertMessage(sceneMessage)
        //整体发送
        fun getMessagesBySceneId(sceneId: String): Flow<List<Message>> = sceneTopicDao.getMessagesBySceneId(sceneId)
}