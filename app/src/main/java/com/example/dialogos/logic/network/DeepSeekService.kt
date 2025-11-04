package com.example.dialogos.logic.network

// data/remote/api/DeepSeekService.kt
import com.example.dialogos.logic.model.DeepSeekRequest
import com.example.dialogos.logic.model.DeepSeekResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Streaming
import java.util.concurrent.Flow


/**
 * 这里的作用是为Retrofit生成API接口,相当于多一个配置方法
 * 用于配置网络请求的URL,请求方法,请求头,请求体等信息
 */
interface DeepSeekService {

    //普通对话聊天
    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Header("Content-Type") contentType: String = "application/json",
        @Body request: DeepSeekRequest
    ): Response<DeepSeekResponse>

    //流式对话聊天
    //注意：流式响应需要不同的方式处理，这里只返回 ResponseBody然后自己再处理封装
     @POST("chat/completions")
     @Streaming
     suspend fun createChatCompletionStream(
         @Header("Authorization") authorization: String,
         @Header("Content-Type") contentType: String = "application/json",
         @Body request: DeepSeekRequest
     ): Response<ResponseBody> // 处理流式响应需要不同的方式

}