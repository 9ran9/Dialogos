package com.example.dialogos.logic.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID


@Entity(tableName = "scene_messages",
        foreignKeys = [  //外键约束
            ForeignKey(entity = SceneTopic::class,
                parentColumns = ["id"], //父表的主键
                childColumns = ["sceneId"],//子表的外键
                onDelete = ForeignKey.CASCADE //删除父表时，同时删除子表
                )
        ],
        indices = [
            Index(value = ["sceneId"]),
            Index(value = ["timestamp"])
        ],
        primaryKeys = ["id"] //主键
    )
@Parcelize
data class Message(
    //随机生成id管理Message
    var id: String = UUID.randomUUID().toString(),
    val sceneId: String,// 外键，关联SceneTopic表的id
    val content: String,
    val type: MessageType,
    val senderId: String? = null,
    val senderName: String? = null,
    val senderAvatarColor: Int? = null,
    val timestamp: Long = System.currentTimeMillis()
): Parcelable {
    val formattedTimestamp: String
        get() {
            val date = Date(timestamp)
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            return format.format(date)
        }
}

enum class MessageType {
    SYSTEM, // System messages (scene started, etc.)
    USER,   // User messages
    AI      // AI character messages
}