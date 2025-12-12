package com.example.stresssense.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.stresssense.data.local.dao.AdviceDao
import com.example.stresssense.data.local.dao.ChatDao
import com.example.stresssense.data.local.dao.PhenotypingDao
import com.example.stresssense.data.local.dao.StressDao
import com.example.stresssense.data.local.entity.AdviceEntity
import com.example.stresssense.data.local.entity.AppUsageEntity
import com.example.stresssense.data.local.entity.ChatMessageEntity
import com.example.stresssense.data.local.entity.Converters
import com.example.stresssense.data.local.entity.NotificationEventEntity
import com.example.stresssense.data.local.entity.ScreenUsageEventEntity
import com.example.stresssense.data.local.entity.StressResultEntity
import com.example.stresssense.data.local.entity.TypingSessionEntity

@Database(
    entities = [
        StressResultEntity::class,
        ScreenUsageEventEntity::class,
        NotificationEventEntity::class,
        TypingSessionEntity::class,
        AppUsageEntity::class,
        ChatMessageEntity::class,
        AdviceEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StressSenseDatabase : RoomDatabase() {

    abstract fun stressDao(): StressDao
    abstract fun phenotypingDao(): PhenotypingDao
    abstract fun chatDao(): ChatDao
    abstract fun adviceDao(): AdviceDao

    companion object {
        const val DATABASE_NAME = "stresssense_db"
    }
}
