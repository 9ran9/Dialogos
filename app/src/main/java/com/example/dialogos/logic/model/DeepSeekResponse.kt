package com.example.dialogos.logic.model

//响应模型data class
//其实对于流式而言，不推荐是
data class DeepSeekResponse(
    val id: String,
    val choices: List<DeepSeekChoice>,
    val usage: DeepSeekUsage?
)

data class DeepSeekChoice(
    val message: DeepSeekMessage,
    val finish_reason: String?
)

data class DeepSeekUsage(
    val prompt_tokens: Int,
    val completion_tokens: Int,
    val total_tokens: Int
)

// 错误响应模型
data class DeepSeekError(
    val error: DeepSeekErrorDetail
)

data class DeepSeekErrorDetail(
    val message: String,
    val type: String,
    val code: String?
)