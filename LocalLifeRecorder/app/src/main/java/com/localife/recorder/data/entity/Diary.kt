package com.localife.recorder.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 心情日记实体类
 * 用于存储用户的日记记录
 */
@Entity(tableName = "diaries")
data class Diary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,              // 主键，自增 ID
    
    val title: String,             // 日记标题（自动生成，取前 10 个字）
    val content: String,           // 日记内容
    val mood: Int,                 // 心情：1-开心，2-难过，3-平静，4-烦躁，5-惊喜
    val date: Long,                // 日期（时间戳）
    val createTime: Long = System.currentTimeMillis(), // 创建时间
    val updateTime: Long = System.currentTimeMillis()  // 更新时间
) {
    companion object {
        // 心情常量
        const val MOOD_HAPPY = 1    // 开心
        const val MOOD_SAD = 2      // 难过
        const val MOOD_CALM = 3     // 平静
        const val MOOD_ANXIOUS = 4  // 烦躁
        const val MOOD_SURPRISED = 5 // 惊喜
        
        // 获取心情名称
        fun getMoodName(mood: Int): String {
            return when (mood) {
                MOOD_HAPPY -> "开心"
                MOOD_SAD -> "难过"
                MOOD_CALM -> "平静"
                MOOD_ANXIOUS -> "烦躁"
                MOOD_SURPRISED -> "惊喜"
                else -> "未知"
            }
        }
        
        // 生成标题（取内容前 10 个字）
        fun generateTitle(content: String): String {
            return if (content.length > 10) {
                content.substring(0, 10) + "..."
            } else {
                content
            }
        }
    }
}
