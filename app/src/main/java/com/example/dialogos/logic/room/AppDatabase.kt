package com.example.dialogos.logic.room


import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.dialogos.MyApplication
import com.example.dialogos.logic.model.AICharacter
import com.example.dialogos.logic.model.Message
import com.example.dialogos.logic.model.SceneTopic

//设置实体类，数据库版本
@Database(entities = [SceneTopic::class, AICharacter::class, Message::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    //对外提供表的访问接口Dao
    abstract fun sceneTopicDao(): SceneTopicDao

    companion object {
        @Volatile //防止重排序，保证多线程安全
        private var instance: AppDatabase? = null

        fun getInstance(): AppDatabase {
            return instance?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    MyApplication.context,  //全局Context
                    AppDatabase::class.java,
                    "dialogos_db"
                ).fallbackToDestructiveMigration() //破坏性迁移
                    .build()
                this.instance = instance
                instance
            }
        }

    }
}