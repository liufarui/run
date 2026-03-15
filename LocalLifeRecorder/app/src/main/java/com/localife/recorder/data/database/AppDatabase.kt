package com.localife.recorder.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.localife.recorder.data.dao.*
import com.localife.recorder.data.entity.*

/**
 * 应用数据库类
 * 使用 Room 框架管理本地数据库
 * 
 * 包含 4 张表：
 * 1. account_records - 记账记录
 * 2. diaries - 心情日记
 * 3. habits - 习惯
 * 4. check_in_records - 打卡记录
 */
@Database(
    entities = [
        AccountRecord::class,   // 记账记录表
        Diary::class,           // 日记表
        Habit::class,           // 习惯表
        CheckInRecord::class    // 打卡记录表
    ],
    version = 1,                // 数据库版本
    exportSchema = false        // 不导出 schema 文件
)
abstract class AppDatabase : RoomDatabase() {
    
    // 声明各个 DAO，通过抽象方法让 Room 自动生成实现
    abstract fun accountRecordDao(): AccountRecordDao
    abstract fun diaryDao(): DiaryDao
    abstract fun habitDao(): HabitDao
    abstract fun checkInRecordDao(): CheckInRecordDao
    
    companion object {
        // 数据库名称
        private const val DATABASE_NAME = "local_life_recorder_db"
        
        // 单例实例（使用 @Volatile 确保线程可见性）
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        /**
         * 获取数据库单例实例
         * 使用双重检查锁定（DCL）确保线程安全
         * @param context 应用上下文
         * @return 数据库实例
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration() // 数据库变更时销毁重建（简单场景适用）
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
