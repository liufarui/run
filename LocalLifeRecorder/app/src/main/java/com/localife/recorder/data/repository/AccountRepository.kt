package com.localife.recorder.data.repository

import com.localife.recorder.data.dao.AccountRecordDao
import com.localife.recorder.data.entity.AccountRecord
import kotlinx.coroutines.flow.Flow

/**
 * 记账数据仓库
 * 封装数据源操作，为 UI 层提供统一的数据接口
 */
class AccountRepository(private val dao: AccountRecordDao) {
    
    // 获取所有记录
    val allRecords: Flow<List<AccountRecord>> = dao.getAllRecords()
    
    /**
     * 获取指定月份的记录
     */
    fun getRecordsByMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<AccountRecord>> {
        return dao.getRecordsByMonth(startOfMonth, endOfMonth)
    }
    
    /**
     * 获取当月总收入（Flow 形式，支持响应式更新）
     */
    fun getTotalIncome(startOfMonth: Long, endOfMonth: Long): Flow<Double?> {
        return dao.getTotalIncome(startOfMonth, endOfMonth)
    }
    
    /**
     * 获取当月总支出（Flow 形式，支持响应式更新）
     */
    fun getTotalExpense(startOfMonth: Long, endOfMonth: Long): Flow<Double?> {
        return dao.getTotalExpense(startOfMonth, endOfMonth)
    }
    
    /**
     * 插入记录
     */
    suspend fun insert(record: AccountRecord): Long {
        return dao.insert(record)
    }
    
    /**
     * 删除记录
     */
    suspend fun delete(record: AccountRecord) {
        dao.delete(record)
    }
    
    /**
     * 根据 ID 获取记录
     */
    suspend fun getRecordById(id: Long): AccountRecord? {
        return dao.getRecordById(id)
    }
}
