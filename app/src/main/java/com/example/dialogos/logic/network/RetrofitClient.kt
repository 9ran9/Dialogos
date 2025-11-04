package com.example.dialogos.logic.network

// data/remote/RetrofitClient.kt
import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Connection
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

/**
 * 这里的逻辑是如何进行网络请求
 * 涵盖拦截器的建立，连接方式的选取，超时时间的设置，以及数据转换的过程
 */
object RetrofitClient {

    private const val BASE_URL = "https://api.deepseek.com/v1/"
    private const val TAG = "RetrofitClient"
    private var isDebug = false

    //json转换器
    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    //OkHttp客户端
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionPool(
                ConnectionPool(5, //最大连接数
                    10, TimeUnit.MINUTES)// 连接存活时间
            ) //连接池
            .connectTimeout(30, TimeUnit.SECONDS) // 连接超时时间
            .readTimeout(120, TimeUnit.SECONDS)  //流式120秒读取时间，给予足够的时间
            .writeTimeout(30, TimeUnit.SECONDS)  // 写入30秒超时时间
            .build()
    }

    //Retrofit构建器
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    //简化调用方式,融合retrofit和service可以直接调用
    val deepSeekService: DeepSeekService by lazy {
        retrofit.create(DeepSeekService::class.java)
    }

    // 连接预热状态
    private var isPreheatedDeepSeekService = false
    private val preheatLock = Any() // 线程锁，单一线程预热

    //预热连接
    fun preheatConnectionDS() = preheatConnection(BASE_URL)
    private fun preheatConnection(url: String) {

        // 确保多线程安全，避免重复预热
        synchronized(preheatLock) {
            if (isPreheatedDeepSeekService) return

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    if (isDebug) {
                        Log.d(TAG, "🔥 开始预热连接...")
                    }
                    // 发送一个轻量级 HEAD 请求来建立连接,其他啥都不做
                    val request = Request.Builder()
                        .url(url)
                        .head()
                        .build()
                    okHttpClient.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            isPreheatedDeepSeekService = true
                            if (isDebug) {
                                Log.d(TAG, "🔥 预热连接成功")
                                // 记录连接信息
                                val connection = response.request.tag(Connection::class.java)
                                Log.d(TAG, "连接信息: $connection")
                            }
                        }
                    }
                } catch (e: Exception) {
                    if (isDebug) {
                        Log.w(TAG, "⚠️ 预热连接失败: ${e.message}")
                    }
                }
            }
        }
    }

}