package com.example.dialogos.logic.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import kotlinx.parcelize.Parcelize
import java.util.UUID

@Entity(
    tableName = "scene_participants",
    primaryKeys = ["sceneId", "id"],
    foreignKeys = [
        ForeignKey(
            entity = SceneTopic::class,
            parentColumns = ["id"],
            childColumns = ["sceneId"],
            onDelete = ForeignKey.CASCADE)
        ],
    indices = [Index(value = ["sceneId"])]
    )
@Parcelize
data class AICharacter(
    var id: String = UUID.randomUUID().toString(),
    val sceneId: String = "",
    var name: String,
    var description: String, // 简短描述
    var systemPrompt: String, // 实际约束内容
    val createdAt: Long = System.currentTimeMillis(),
    val avatarColor: Int = generateRandomColor() //随机颜色
): Parcelable {
    companion object {
        private fun generateRandomColor(): Int {
            val colors = listOf(
                0xFFFF6B6B, 0xFF4ECDC4, 0xFF45B7D1, 0xFF96CEB4,
                0xFFF7DC6F, 0xFFBB8FCE, 0xFF85C1E9, 0xFFF8C471
            )
            return colors.random().toInt()
        }
    }
}