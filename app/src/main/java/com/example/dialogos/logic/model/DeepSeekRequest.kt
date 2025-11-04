package com.example.dialogos.logic.model

//依据DeepSeek API的请求模型构建自己的data class
//其实可以一定程度上的删减

data class DeepSeekRequest(
    val model: String = "deepseek-chat",
    val messages: List<DeepSeekMessage>,
    val stream: Boolean = false,
    val temperature: Double = 0.7,
    val max_tokens: Int? = null
)

data class DeepSeekMessage(
    val role: String, // "system", "user", "assistant"
    val content: String
)

