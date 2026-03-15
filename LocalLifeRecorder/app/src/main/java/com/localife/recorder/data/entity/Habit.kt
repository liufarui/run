package com.localife.recorder.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 习惯实体类
 * 用于存储用户创建的习惯
 */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,              // 主键，自增 ID
    
    val name: String,              // 习惯名称
    val frequency: Int = 1,        // 打卡频率：1-每天（当前仅支持每天）
    val createDate: Long,          // 创建日期（时间戳）
    val isActive: Boolean = true   // 是否启用
) {
    companion object {
        // 频率常量
        const val FREQUENCY_DAILY = 1  // 每天
    }
}
