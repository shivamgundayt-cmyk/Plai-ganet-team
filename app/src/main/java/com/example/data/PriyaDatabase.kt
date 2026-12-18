package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.AccessKeyRecordEntity
import com.example.model.AgentConfigEntity
import com.example.model.ChatMessageEntity
import com.example.model.DailyReportEntity
import com.example.model.MediaProjectEntity
import com.example.model.SocialDraftEntity
import com.example.model.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        AgentConfigEntity::class,
        ChatMessageEntity::class,
        DailyReportEntity::class,
        AccessKeyRecordEntity::class,
        SocialDraftEntity::class,
        MediaProjectEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PriyaDatabase : RoomDatabase() {
    abstract fun priyaDao(): PriyaDao

    companion object {
        @Volatile
        private var INSTANCE: PriyaDatabase? = null

        fun getInstance(context: Context): PriyaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PriyaDatabase::class.java,
                    "priya_ai_org.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
