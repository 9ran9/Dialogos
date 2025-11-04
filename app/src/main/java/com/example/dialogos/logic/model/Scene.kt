package com.example.dialogos.logic.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.UUID


//整合的数据类
@Parcelize
data class Scene(val id:String = UUID.randomUUID().toString() ,
                 val topic: String = "默认主题",
                 val participants: List<AICharacter>, //其中的数据类型也要序列化
                 var messages: List<Message>,
                 val createdAt: Long = System.currentTimeMillis(),
                 val updatedAt: Long = System.currentTimeMillis()
): Parcelable{
    val participantsNames: String
        get() = participants.joinToString(separator = ",") { it.name }
}
