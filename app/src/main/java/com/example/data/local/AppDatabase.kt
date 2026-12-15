package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.CreditDao
import com.example.data.local.dao.SavedScriptDao
import com.example.data.local.dao.StudioDraftDao
import com.example.data.local.dao.VideoProjectDao
import com.example.data.local.entity.CreditTransactionEntity
import com.example.data.local.entity.CreditWalletEntity
import com.example.data.local.entity.SavedScriptEntity
import com.example.data.local.entity.StudioDraftEntity
import com.example.data.local.entity.VideoProjectEntity

@Database(
    entities = [
        StudioDraftEntity::class,
        VideoProjectEntity::class,
        SavedScriptEntity::class,
        CreditWalletEntity::class,
        CreditTransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studioDraftDao(): StudioDraftDao
    abstract fun videoProjectDao(): VideoProjectDao
    abstract fun savedScriptDao(): SavedScriptDao
    abstract fun creditDao(): CreditDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_image_to_video_pro.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
