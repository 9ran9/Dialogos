package com.example.dialogos.logic.network


import android.util.Log
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.DeepSeekMessage
import com.example.dialogos.logic.model.DeepSeekRequest
import com.example.dialogos.logic.model.DeepSeekResponse
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.MessageType
import com.example.dialogos.tool.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import com.example.dialogos.tool.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONObject


/**
 * 主要逻辑是处理调用哪个Service，以及如何处理返回结果
 */
//调用DeepSeek API进行对话
object DeepSeekRepository {

    private val deepSeekService = RetrofitClient.deepSeekService
    private val apiKey = Config.deepSeekApiKey
    private val TAG = "DeepSeekRepository"
    private val isDebug = true

    suspend fun sendMessage(
        messages: List<DeepSeekMessage>,
        temperature: Double = 0.7
    ): Result<DeepSeekResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val request = DeepSeekRequest(
                    messages = messages,
                    temperature = temperature
                )

                val response: Response<DeepSeekResponse> =
                    deepSeekService.createChatCompletion(
                        authorization = "Bearer $apiKey",
                        request = request
                    )

                if (response.isSuccessful) {
                    response.body()?.let { body ->
                        Result.Success(body)
                    } ?: Result.Error(Exception("Response body is null"))
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = try {
                        // 尝试解析错误信息
                        // 这里需要根据实际的错误响应格式调整
                        "API Error: ${response.code()} - $errorBody"
                    } catch (e: Exception) {
                        "API Error: ${response.code()}"
                    }
                    Result.Error(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }


    //流式调用DeepSeek API进行对话，用Flow的方式返回结果
    suspend fun sendMessageStream(
        messages: List<DeepSeekMessage>,
        temperature: Double = 0.7
    ) : Flow<String?> = flow {
        try {
            val request = DeepSeekRequest(
                messages = messages,
                temperature = temperature,
                stream = true
            )
            val startTime = System.currentTimeMillis()
            if (isDebug){
                Log.d(TAG, "sendMessageStream:开始请求")
                Log.d(TAG, "sendMessageStream:请求参数：$request")
            }
            //这里其实就进行了网络连接，返回一个ResponseBody对象。
            val response = deepSeekService.createChatCompletionStream(
                authorization = "Bearer $apiKey",
                request = request
            )
            val endTime = System.currentTimeMillis()
            if (isDebug){
                val time = (endTime - startTime)/1000
                Log.d(TAG, "sendMessageStream:请求完成，耗时：$time}秒")
                Log.d(TAG, "sendMessageStream:请求完成，解析数据:")
            }
            if (response.isSuccessful) {
                response.body()?.let {
                    val body = it.source()
                    //逐行获取body内容
                    while (!body.exhausted()){
                        val line = body.readUtf8Line()?:continue
                        //处理SSE格式,其实可以先获得数据，再写解析逻辑
                        when(val content = parseSSEData(line)){
                            null -> {
                                continue
                            }
                            "[DONE]"-> {
                                //正常的return结束流式
                                return@flow
                            }
                            else -> {
                                if(isDebug){
                                    Log.d(TAG, "emit数据： $content")
                                }
                                emit(content)
                            }
                        }

                    }
                } ?: Result.Error(Exception("Response body is null"))
            } else {
                //这里感觉可以依据对应的文档去做相应的输出
                when (response.code()) {
                    400 ->{
                        Log.d(TAG, "sendMessageStream: 响应失败：请求体格式错误")

                    }
                    401->{
                        Log.d(TAG, "sendMessageStream: 响应失败：认证失败")
                        Log.d(TAG, "api: $apiKey")
                        Log.d(TAG, "sendMessageStream: 响应失败：认证失败")
                    }

                }
                Log.e(TAG, "sendMessageStream: 响应失败：${response.code()}"+response.errorBody(), )
                null
            }

        }catch (e: Exception){
            Log.e(TAG, "sendMessageStream:${e.message}")
        }

    }

    /**
     * 解析类SSE格式数据
     * SSE格式数据格式：
     * data: {map数据} 和data: [DONE]
     * null: 表示数据为空
     * [DONE]: 表示数据结束
     * 本质就是根据它给的数据来进行数据筛选。
     */
    private fun parseSSEData(line: String): String? {
        if(line.isEmpty()){
            return null
        }
        val data = line.substring(6)//移除 “data: ”前缀
        when {
            data == "[DONE]"->{
                return "[DONE]"
            }
            else->{
                //把数据json化，其实也是因为习惯，不然就可以想处理list来处理了
                val jsonObject = JSONObject(data)
                //根据数据类型进行处理
                //{"choices":[{"index":0,"delta":{"content":"！"},"logprobs":null,"finish_reason":null}]}
                val choices = jsonObject.getJSONArray("choices") //获取choices数组:[]
                val firstChoice = choices.getJSONObject(0) //获取第一个choice{}
                val delta = firstChoice.getJSONObject("delta")//获取delta{}
                val content = delta.getString("content")//获取content内容
                return content
            }
        }

    }

    fun preheatConnectionDS() {
        RetrofitClient.preheatConnectionDS()
    }

    // 将我们的消息格式转换为DeepSeek的消息格式
    fun convertToDeepSeekMessages(
        sceneTopic: String,
        character: AICharacter,
        conversationHistory: List<Message>
    ): List<DeepSeekMessage> {
        val messages = mutableListOf<DeepSeekMessage>()

        // 系统提示词 - 结合场景主题和角色设定
        val systemPrompt = """
            你正在参与一个关于"${sceneTopic}"的对话。
            你的角色设定是：${character.name} - ${character.description}
            
            请严格按照以下角色设定进行回复：
            ${character.systemPrompt}
            
            请保持角色的一致性，用符合角色设定的语言风格和知识范围进行回复。
            回复要自然、符合对话上下文。
        """.trimIndent()

        messages.add(DeepSeekMessage(role = "system", content = systemPrompt))

        // 添加对话历史
        conversationHistory.forEach { message ->
            when (message.type) {
                MessageType.USER -> {
                    messages.add(DeepSeekMessage(role = "user", content = message.content))
                }
                MessageType.AI -> {
                    // 只添加当前角色的历史消息，或者其他所有AI的消息
                    // 这里我们添加所有AI消息，让模型了解上下文
                    messages.add(DeepSeekMessage(role = "assistant", content = message.content))
                }
                MessageType.SYSTEM -> {
                    // 系统消息通常不发送给API
                }
            }
        }

        return messages
    }
}