package com.example.dialogos.logic.network

import android.util.Log
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.RequestBody
import okhttp3.Response
import okio.BufferedSink
import okio.GzipSink
import okio.buffer
import java.io.IOException

class TimingInterceptor : Interceptor {

    private val TAG = "Interceptor"

    //用okhttp的响应头，毕竟拦截器是okhttp在使用
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()


        Log.d(TAG, "🚀 开始请求: ${request.url}")

        try {
            val response = chain.proceed(request)
            val endTime = System.nanoTime()
            val duration = (endTime - startTime) / 1e6 // 转换为毫秒

            Log.d(TAG, "✅ 请求完成: ${request.url}")
            Log.d(TAG, "⏱️ 总耗时: ${duration}ms")
            Log.d(TAG, "📊 响应码: ${response.code}")

            return response
        } catch (e: Exception) {
            val endTime = System.nanoTime()
            val duration = (endTime - startTime) / 1e6
            Log.e(TAG, "❌ 请求失败: ${request.url},+${e.message},耗时: ${duration}ms")
            throw e
        }
    }
}

// 更详细的耗时分析拦截器
class DetailedTimingInterceptor : Interceptor {
    private val TAG = "Interceptor"
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.nanoTime()

        // DNS 解析开始
        val dnsStart = System.nanoTime()
        Log.d(TAG, "🔍 DNS 解析开始")

        val response = chain.proceed(request)

        val totalTime = (System.nanoTime() - startTime) / 1e6
        val dnsTime = (System.nanoTime() - dnsStart) / 1e6

        Log.d(TAG, """
        📊 请求耗时分析:
        ├── 总耗时: ${totalTime}ms
        ├── DNS 解析: ${dnsTime}ms  
        ├── 响应码: ${response.code}
        ├── 响应大小: ${response.body?.contentLength() ?: 0} bytes
        └── URL: ${request.url}
        """.trimIndent())

        return response
    }
}

/**
 * 🎯 GZIP请求体压缩，
 * ✅ 适用场景：历史聊天记录太多，DS又不缓存上下文
 * ✅ 优化效果：减少网络传输量，提升响应速度
 * 但是这个压缩后的请求体有问题
 */
class GzipRequestInterceptor : Interceptor {
    private val TAG = "Interceptor"
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalBody = originalRequest.body

        // 🎯 优化逻辑：只对符合条件的请求压缩
        if (shouldCompress(originalBody)) {
            //创建压缩后的请求体
            val compressedRequest = originalRequest.newBuilder()
                .header("Content-Encoding", "gzip")//使得BridgeInterceptor压缩响应体
                .method(originalRequest.method, originalBody?.let { createGzipBody(it) })
                .build()
            Log.d(TAG, "压缩请求体:${compressedRequest.url} ")
            return chain.proceed(compressedRequest)
        }

        // 不符合条件，直接传递
        return chain.proceed(originalRequest)
    }

    private fun shouldCompress(body: RequestBody?): Boolean {
        return body != null &&
                body.contentType()?.toString()?.contains("application/json") == true &&
                body.contentLength() > 512*1024 // 🎯 只压缩大于512MB的JSON
    }

    //创建压缩后的请求体
    private fun createGzipBody(body: RequestBody): RequestBody {
        return object : RequestBody() {
            override fun contentType(): MediaType? = body.contentType()
            override fun contentLength(): Long = -1 // 压缩后长度未知

            override fun writeTo(sink: BufferedSink) {
                val gzipSink = GzipSink(sink).buffer() // 创建gzip压缩流
                body.writeTo(gzipSink)// 写入压缩流
                gzipSink.close()// 关闭压缩流
            }
        }
    }
}
