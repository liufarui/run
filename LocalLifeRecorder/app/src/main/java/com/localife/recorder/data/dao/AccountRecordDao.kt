package com.localife.recorder.data.dao

import androidx.room.*
import com.localife.recorder.data.entity.AccountRecord
import kotlinx.coroutines.flow.Flow

/**
 * 记账记录数据访问对象
 * 定义对 account_records 表的所有数据库操作
 */
@Dao
interface AccountRecordDao {
    
    /**
     * 插入记账记录
     * @param record 记账记录实体
     * @return 插入的记录 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: AccountRecord): Long
    
    /**
     * 删除记账记录
     * @param record 记账记录实体
     */
    @Delete
    suspend fun delete(record: AccountRecord)
    
    /**
     * 获取所有记账记录（按日期倒序）
     * @return Flow 形式的记录列表，支持响应式更新
     */
    @Query("SELECT * FROM account_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<AccountRecord>>
    
    /**
     * 获取指定月份的记账记录
     * @param startOfMonth 月份起始时间戳
     * @param endOfMonth 月份结束时间戳
     * @return 该月份的所有记录
     */
    @Query("SELECT * FROM account_records WHERE date >= :startOfMonth AND date <= :endOfMonth ORDER BY date DESC")
    fun getRecordsByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<AccountRecord>>
    
    /**
     * 计算指定时间范围内的总收入
     * @param startOfMonth 起始时间戳
     * @param endOfMonth 结束时间戳
     * @return 总收入金额（Flow 形式，支持响应式更新）
     */
    @Query("SELECT SUM(amount) FROM account_records WHERE date >= :startOfMonth AND date <= :endOfMonth AND type = 1")
    fun getTotalIncome(startOfMonth: Long, endOfMonth: Long): Flow<Double?>
    
    /**
     * 计算指定时间范围内的总支出
     * @param startOfMonth 起始时间戳
     * @param endOfMonth 结束时间戳
     * @return 总支出金额（Flow 形式，支持响应式更新）
     */
    @Query("SELECT SUM(amount) FROM account_records WHERE date >= :startOfMonth AND date <= :endOfMonth AND type = 2")
    fun getTotalExpense(startOfMonth: Long, endOfMonth: Long): Flow<Double?>
    
    /**
     * 根据 ID 获取记账记录
     * @param id 记录 ID
     * @return 记账记录实体
     */
    @Query("SELECT * FROM account_records WHERE id = :id")
    suspend fun getRecordById(id: Long): AccountRecord?
}
