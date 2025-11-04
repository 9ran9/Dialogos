package com.example.dialogos.logic.room

import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.MessageType
import com.example.dialogos.logic.model.SceneTopic

object TestDataInitializer {
    /**
     * 初始化测试数据
     */
    suspend fun initializeTestData(sceneDao: SceneTopicDao) {
        // 清空现有数据（可选）
        //sceneDao.deleteAllThemes()

        // 初始化默认主题和场景
        val defaultThemes = listOf(
            SceneTopic(
                content = "科技聊天",
                id = "scene_1",
                createdAt = System.currentTimeMillis() - 5 * 24 * 60 * 60 * 1000 // 5天前
            ),
            SceneTopic(
                content = "学习讨论",
                id = "scene_2",
                createdAt = System.currentTimeMillis() - 3 * 24 * 60 * 60 * 1000 // 3天前
            ),
            SceneTopic(
                content = "日常对话",
                id = "scene_3",
                createdAt = System.currentTimeMillis() - 1 * 24 * 60 * 60 * 1000 // 1天前
            ),
            SceneTopic(
                content = "工作协作",
                id = "scene_4",
                createdAt = System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000 // 2天前
            ),
            SceneTopic(
                content = "创意头脑风暴",
                id = "scene_5",
                createdAt = System.currentTimeMillis() // 现在
            )
        )

        // 插入主题
        defaultThemes.forEach { sceneDao.insertSceneTopic(it) }

        // 初始化参与者
        initializeParticipants(sceneDao)

        // 初始化消息
        initializeMessages(sceneDao)
    }

    private suspend fun initializeParticipants(sceneDao: SceneTopicDao) {
        // 为每个场景创建参与者
        val participants = listOf(
            // 场景1的参与者
            AICharacter(sceneId = "scene_1", id = "ai_1", name = "TechBot", description = "AI助手", systemPrompt = "你好！我是TechBot，专门讨论科技话题。"),
            AICharacter(sceneId = "scene_1", id = "user_1", name = "用户", description = "用户", systemPrompt = ""),

            // 场景2的参与者
            AICharacter(sceneId = "scene_2", id = "ai_2", name = "StudyBuddy", description = "学习助手", systemPrompt = "我是StudyBuddy，你的学习助手。"),
            AICharacter(sceneId = "scene_2", id = "user_1", name = "用户", description = "用户", systemPrompt = ""),

            // 场景3的参与者
            AICharacter(sceneId = "scene_3", id = "ai_3", name = "ChatPal", description = "聊天伙伴", systemPrompt = "嗨！今天过得怎么样？"),
            AICharacter(sceneId = "scene_3", id = "user_1", name = "用户", description = "用户", systemPrompt = ""),

            // 场景4的参与者
            AICharacter(sceneId = "scene_4", id = "ai_4", name = "WorkMate", description = "工作助手", systemPrompt = "我是WorkMate，你的工作助手。"),
            AICharacter(sceneId = "scene_4", id = "user_1", name = "用户", description = "用户", systemPrompt = ""),

            // 场景5的参与者
            AICharacter(sceneId = "scene_5", id = "ai_5", name = "IdeaGenius", description = "创意助手", systemPrompt = "我是IdeaGenius，让我们开始创意头脑风暴吧！")
        )

        sceneDao.insertAICharacter(participants)
    }

    private suspend fun initializeMessages(sceneDao: SceneTopicDao) {
        val baseTime = System.currentTimeMillis()

        // 场景1的消息 - 科技聊天
        val messages1 = listOf(
            Message(id = "msg_1_1", sceneId = "scene_1", content = "你好！我是TechBot，专门讨论科技话题。", senderId = "ai_1", senderName = "TechBot", type = MessageType.AI, timestamp = baseTime - 5000),
            Message(id = "msg_1_2", sceneId = "scene_1", content = "你好，我对人工智能很感兴趣。", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 4000),
            Message(id = "msg_1_3", sceneId = "scene_1", content = "人工智能是当前最令人兴奋的技术领域之一！", senderId = "ai_1", senderName = "TechBot", type = MessageType.AI, timestamp = baseTime - 3000),
            Message(id = "msg_1_4", sceneId = "scene_1", content = "能给我介绍一些AI的应用场景吗？", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 2000),
            Message(id = "msg_1_5", sceneId = "scene_1", content = "当然！AI在医疗、教育、自动驾驶等领域都有广泛应用。", senderId = "ai_1", senderName = "TechBot", type = MessageType.AI, timestamp = baseTime - 1000)
        )

        // 场景2的消息 - 学习讨论
        val messages2 = listOf(
            Message(id = "msg_2_1", sceneId = "scene_2", content = "我是StudyBuddy，你的学习助手。", senderId = "ai_2", senderName = "StudyBuddy", type = MessageType.AI, timestamp = baseTime - 10000),
            Message(id = "msg_2_2", sceneId = "scene_2", content = "我在学习Kotlin编程，有什么建议？", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 9000),
            Message(id = "msg_2_3", sceneId = "scene_2", content = "建议从基础语法开始，然后尝试小项目。", senderId = "ai_2", senderName = "StudyBuddy", type = MessageType.AI, timestamp = baseTime - 8000),
            Message(id = "msg_2_4", sceneId = "scene_2", content = "好的，我会尝试写一个简单的Android应用。", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 7000)
        )

        // 场景3的消息 - 日常对话
        val messages3 = listOf(
            Message(id = "msg_3_1", sceneId = "scene_3", content = "嗨！今天过得怎么样？", senderId = "ai_3", senderName = "ChatPal", type = MessageType.AI, timestamp = baseTime - 15000),
            Message(id = "msg_3_2", sceneId = "scene_3", content = "还不错，刚刚完成了一些工作。", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 14000),
            Message(id = "msg_3_3", sceneId = "scene_3", content = "那太好了！有什么想聊的吗？", senderId = "ai_3", senderName = "ChatPal", type = MessageType.AI, timestamp = baseTime - 13000),
            Message(id = "msg_3_4", sceneId = "scene_3", content = "也许我们可以聊聊电影？", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 12000),
            Message(id = "msg_3_5", sceneId = "scene_3", content = "当然！我最近看了一部很棒的科幻片。", senderId = "ai_3", senderName = "ChatPal", type = MessageType.AI, timestamp = baseTime - 11000)
        )

        // 场景4的消息 - 工作协作
        val messages4 = listOf(
            Message(id = "msg_4_1", sceneId = "scene_4", content = "我是WorkMate，你的工作助手。", senderId = "ai_4", senderName = "WorkMate", type = MessageType.AI, timestamp = baseTime - 20000),
            Message(id = "msg_4_2", sceneId = "scene_4", content = "我需要准备一个项目计划。", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 19000),
            Message(id = "msg_4_3", sceneId = "scene_4", content = "我可以帮你制定项目时间线和任务分配。", senderId = "ai_4", senderName = "WorkMate", type = MessageType.AI, timestamp = baseTime - 18000)
        )

        // 场景5的消息 - 创意头脑风暴
        val messages5 = listOf(
            Message(id = "msg_5_1", sceneId = "scene_5", content = "我是IdeaGenius，让我们开始创意头脑风暴吧！", senderId = "ai_5", senderName = "IdeaGenius", type = MessageType.AI, timestamp = baseTime - 25000),
            Message(id = "msg_5_2", sceneId = "scene_5", content = "我想开发一个帮助人们学习的应用。", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 24000),
            Message(id = "msg_5_3", sceneId = "scene_5", content = "很好的想法！我们可以加入游戏化元素。", senderId = "ai_5", senderName = "IdeaGenius", type = MessageType.AI, timestamp = baseTime - 23000),
            Message(id = "msg_5_4", sceneId = "scene_5", content = "对！比如积分系统和成就徽章。", senderId = "user_1", senderName = "用户", type = MessageType.USER, timestamp = baseTime - 22000),
            Message(id = "msg_5_5", sceneId = "scene_5", content = "还可以加入社交功能，让用户互相学习。", senderId = "ai_5", senderName = "IdeaGenius", type = MessageType.AI, timestamp = baseTime - 21000)
        )

        // 插入所有消息
        val allMessages = messages1 + messages2 + messages3 + messages4 + messages5
        sceneDao.insertMessage(allMessages)
    }
}