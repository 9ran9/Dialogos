package com.example.dialogos.ui.chat

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.dialogos.logic.cache.SceneRepository
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.DeepSeekMessage
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.MessageType
import com.example.dialogos.logic.model.Scene
import com.example.dialogos.logic.model.SceneTopic
import com.example.dialogos.logic.network.DeepSeekRepository
import com.example.dialogos.tool.Event
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


//TODO: 完成了缓存，以及和数据库的flow实时更新 √
//TODO: 准备编写网络请求啦，也要用到flow实时更新,注意网络层的数据先logd调试。
class ChatViewModel()  : ViewModel() {

    private var debugEnabled = true
    private val TAG = "ChatViewModel"


    //场景id
    private val _scene = MutableLiveData<SceneTopic>()
    val scene: LiveData<SceneTopic> get() = _scene


    //数据库稳定信息,
    private val _messages = MutableLiveData<List<Message>>(emptyList())
    //不如直接这样写。。。
    //private val a = SceneRepository.observeMessages(_scene.value?.id!!).asLiveData()

    //DeepSeekMessage格式信息,直接用map进行数据转换
    private val deepSeekMessages get() = _messages.value?.map{
        when (it.type) {
            MessageType.USER -> {
                DeepSeekMessage(
                    role = "user",
                    content = it.content
                )
            }
            MessageType.SYSTEM -> {
                DeepSeekMessage(
                    role = "system",
                    content = it.content
                )
            }
            MessageType.AI -> {
                DeepSeekMessage(
                    role = "assistant",
                    content = it.content
                )
            }
        }

    }
    //流式临时信息
    private val _streamMessages = MutableLiveData<Message?>()
    //对外显示的合并性消息
    val messages: LiveData<List<Message>> = MediatorLiveData<List<Message>>().apply {
        addSource(_messages) {
            value = it
        }
        addSource(_streamMessages) {
            it?.let {
                value = _messages.value?.plus(it)
            }
        }
    }

    //AI数据,
    private val _aiCharacters = MutableLiveData<List<AICharacter>>(emptyList())
    val aiCharacters: LiveData<List<AICharacter>> get() = _aiCharacters

    //输入框
    private  val _userInput = MutableLiveData<String>()
    var userInputData: String?
        get() = _userInput.value
        set(value) {
            _userInput.value = value
        }

    //进度条，不知道用不用
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    //滑动到底部显示按钮
    private val _isShowToBottom  = MutableLiveData<Boolean>(true)
    val isShowToBottom: LiveData<Boolean> get() = _isShowToBottom

    fun isShowToBottom( isShowToBottom: Boolean ) {
        _isShowToBottom.value = isShowToBottom
    }

    //流式管理流式消息
    private val _currentSceneId = MutableStateFlow<String?>(null)

    init {
        //初始单一调用，启动实时监测
        startRealTimeObservation()
    }

    private  var sendJob: Job? = null

    //进入数据变化
    fun setSceneTopic(topic: SceneTopic) {
        _scene.value = topic
        //更新数值
        _currentSceneId.value = topic.id

        sendJob?.cancel()  //取消之前的流
        sendJob = null  //清空之前的job

        //预连接DeepSeek
        viewModelScope.launch(Dispatchers.IO) {
            DeepSeekRepository.preheatConnectionDS()
        }
        _streamMessages.value?.let {
            //避免多次归null
            _streamMessages.value = null
        }

    }

    fun sentMessage(context:String){
        if (context.isNotBlank()){
            sentMessageNetWork(context)
        }else{
            sentMessageTestNetWork()
        }
    }


    private fun sentMessageNetWork(context:String){
        sendJob?.cancel()  //取消之前的流
        sendJob = null  //清空之前的job

        if (debugEnabled){
            Log.d(TAG, "发送消息: $context")
        }
        sendJob = viewModelScope.launch(Dispatchers.IO) {
            //构建用户输入的message,插入数据库
            val message = createMessage(context, MessageType.USER)
            SceneRepository.addMessage(scene.value?.id!!, message)

            //创建临时AI消息用于流式显示,默认第一个AI角色
            val tempAiMessage = createMessage(" ",MessageType.AI,aiCharacters.value?.first())

            val accumulatedContent = StringBuilder()
            val delayTime = 100L //ms控制发送间隔
            var lastTime = System.currentTimeMillis()
            var Index = 0 //缓存索引
            val addLength = 3 //每次增加的字符数
            DeepSeekRepository.sendMessageStream(deepSeekMessages!!)
                .collect { response ->
                    if (sendJob == null || sendJob!!.isCancelled){
                        return@collect
                    }
                //发送网络请求，collect会阻塞线程，直到流式结束
                if (response!= null) {
                    accumulatedContent.append(response)//逐字累加

                    val nowTime = System.currentTimeMillis()
                    //控制更新间隔
                    if(nowTime-lastTime>delayTime && Index<accumulatedContent.length){
                        //切换到主线程，更新临时消息
                        val tempContent = accumulatedContent.substring(0,Index+1).toString()
                        Index += addLength
                        withContext(Dispatchers.Main) {
                            _streamMessages.value = tempAiMessage.copy(
                                content = tempContent)//实时更新临时消息
                            }
                        lastTime = nowTime
                    }
                }
            }
            if (sendJob == null || sendJob!!.isCancelled){
                return@launch
            }
            //流式结束,清理剩下的内容
            if(Index<accumulatedContent.length){
                while( Index<accumulatedContent.length){
                    val tempContent = accumulatedContent.substring(0,Index+1).toString()
                    Index += addLength
                    withContext(Dispatchers.Main) {
                            _streamMessages.value = tempAiMessage.copy(
                                content = tempContent)//实时更新临时消息

                    }
                    //延时
                    delay(delayTime)
                }
            }
            if (Index<accumulatedContent.length){
                //处理完结内容
                withContext(Dispatchers.Main) {
                    _streamMessages.value = tempAiMessage.copy(
                        content = accumulatedContent.toString()
                    )
                }
                delay(delayTime)
            }

            //流式结束,先插入数据库，后删除临时消息
            SceneRepository.addMessage(scene.value?.id!!,
                tempAiMessage.copy(content = accumulatedContent.toString()))
            //liveData的值只能在主线程更新，这里异步postValue到主线程更新数据。
            _streamMessages.postValue(null)

        }

    }

    private fun createMessage(content: String, type: MessageType, aICharacter: AICharacter? = null): Message {
                return when(type){
                    MessageType.USER -> {
                        Message(
                            sceneId = scene.value?.id!!,
                            content = content,
                            senderName = "user",
                            type = type,)
                    }
                    MessageType.AI -> {
                        Message(
                            sceneId = scene.value?.id!!,
                            content = content,
                            type = type,
                            senderId = aICharacter?.id,
                            senderName = aICharacter?.name,
                            )
                    }
                    else -> {
                        Message(
                            sceneId = scene.value?.id!!,
                            content = content,
                            type = type,)
                    }

                }
    }


    private fun sentMessageTestNetWork(){
        //构造DeepSeekMessage
        val testMessages = listOf(
            DeepSeekMessage(role = "system", content = "你是一个有用的助手"),
            DeepSeekMessage(role = "user", content = "你好，请问你可以帮助我什么？"),
        )
        if (debugEnabled){
            Log.d(TAG, "测试DeepSeekMessage")
        }
        viewModelScope.launch(Dispatchers.IO) {

            DeepSeekRepository.sendMessageStream(testMessages).collect { response ->

            }

        }
    }


    //动态监测-实时更新
    private fun startRealTimeObservation() {
        //room->cache->liveData
        //当数据变化时，会自动向上emit新数据，触发这里的collect，
        //然后结合LiveData的观察者模式，UI自动更新
        viewModelScope.launch {
            _currentSceneId
                //用flapMapLatest，避免重复请求,自动管理订阅
                .flatMapLatest { sceneId->
                sceneId?.let {
                     SceneRepository.observeMessages(it)
                         .onStart {if (debugEnabled){
                             Log.d(TAG, "开始实时监测$it")}  }
                         .cancellable()
                         .onCompletion {
                             if (debugEnabled){
                                 Log.d(TAG, "结束实时监测$it")
                             }
                         }
                }?: flowOf(emptyList())
            }.collect{ newMessages ->
                if (newMessages.isNotEmpty()){
                    if (debugEnabled){
                        Log.d(TAG, "实时更新消息: $newMessages")
                    }
                    _messages.value = newMessages
                }
            }

        }

        viewModelScope.launch {
            _currentSceneId
                //用flapMapLatest，避免重复请求,自动管理订阅
                .flatMapLatest { sceneId->
                sceneId?.let {
                     SceneRepository.observeAICharacters(it)
                         .cancellable()
                    }?: flowOf(emptyList())
                }.collect{ newCharacters ->
                    if (newCharacters.isNotEmpty()){
                        _aiCharacters.value = newCharacters
                        }
                }
        }
    }

    private fun generateId(): String = System.currentTimeMillis().toString()
}

