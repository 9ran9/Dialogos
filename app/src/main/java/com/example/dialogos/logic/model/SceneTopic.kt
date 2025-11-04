package com.example.dialogos.logic.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

//主表
@Entity(tableName = "SCENE_TOPICS",
        indices = [  //索引，加速查询
            Index(value = ["created_at"], unique = false)
        ]
    )
data class SceneTopic(
    @PrimaryKey
    var id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "title")
    var content: String,

    @ColumnInfo(name = "created_at")
    var createdAt: Long = System.currentTimeMillis()
    )
