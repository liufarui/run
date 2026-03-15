package com.localife.recorder.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * 记账记录实体类
 * 用于存储用户的收支记录
 */
@Entity(tableName = "account_records")
data class AccountRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,              // 主键，自增 ID
    
    val amount: Double,            // 金额
    val type: Int,                 // 类型：1-收入，2-支出
    val category: Int,             // 分类：1-餐饮，2-交通，3-购物，4-其他
    val date: Long,                // 日期（时间戳）
    val remark: String = "",       // 备注
    val createTime: Long = System.currentTimeMillis() // 创建时间
) {
    companion object {
        // 类型常量
        const val TYPE_INCOME = 1   // 收入
        const val TYPE_EXPENSE = 2  // 支出
        
        // 分类常量
        const val CATEGORY_DINING = 1      // 餐饮
        const val CATEGORY_TRANSPORT = 2   // 交通
        const val CATEGORY_SHOPPING = 3    // 购物
        const val CATEGORY_OTHER = 4       // 其他
        
        // 获取分类名称
        fun getCategoryName(category: Int): String {
            return when (category) {
                CATEGORY_DINING -> "餐饮"
                CATEGORY_TRANSPORT -> "交通"
                CATEGORY_SHOPPING -> "购物"
                CATEGORY_OTHER -> "其他"
                else -> "未知"
            }
        }
        
        // 获取类型名称
        fun getTypeName(type: Int): String {
            return when (type) {
                TYPE_INCOME -> "收入"
                TYPE_EXPENSE -> "支出"
                else -> "未知"
            }
        }
    }
}
