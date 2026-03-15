package com.localife.recorder.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 打卡记录实体类
 * 用于存储用户的打卡记录，与习惯关联
 * 使用外键关联 habits 表，当习惯删除时，打卡记录级联删除
 */
@Entity(
    tableName = "check_in_records",
    foreignKeys = [ForeignKey(
        entity = Habit::class,
        childColumns = ["habitId"],
        parentColumns = ["id"],
        onDelete = ForeignKey.CASCADE // 习惯删除时，打卡记录同步删除
    )],
    indices = [Index(value = ["habitId"])] // 为 habitId 创建索引，提高查询效率
)
data class CheckInRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,              // 主键，自增 ID
    
    val habitId: Long,             // 关联的习惯 ID（外键）
    val checkInDate: Long,         // 打卡日期（时间戳）
    val createTime: Long = System.currentTimeMillis() // 创建时间
)
