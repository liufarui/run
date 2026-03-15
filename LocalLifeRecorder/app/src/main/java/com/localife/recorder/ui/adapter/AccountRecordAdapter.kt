package com.localife.recorder.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.localife.recorder.R
import com.localife.recorder.data.entity.AccountRecord
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * 记账记录列表适配器
 * 使用 ListAdapter 自动处理数据更新和动画
 */
class AccountRecordAdapter(
    private val onItemClick: (AccountRecord) -> Unit
) : ListAdapter<AccountRecord, AccountRecordAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_account_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvAmount: TextView = itemView.findViewById(R.id.tv_amount)
        private val tvCategory: TextView = itemView.findViewById(R.id.tv_category)
        private val tvRemark: TextView = itemView.findViewById(R.id.tv_remark)
        private val tvDate: TextView = itemView.findViewById(R.id.tv_date)

        fun bind(record: AccountRecord) {
            // 格式化金额
            val amountText = if (record.type == AccountRecord.TYPE_INCOME) {
                "+¥${String.format(Locale.CHINA, "%.2f", record.amount)}"
            } else {
                "-¥${String.format(Locale.CHINA, "%.2f", record.amount)}"
            }
            tvAmount.text = amountText
            
            // 设置金额颜色（收入红色，支出绿色）
            tvAmount.setTextColor(
                if (record.type == AccountRecord.TYPE_INCOME) 
                    0xFFFF0000.toInt() 
                else 
                    0xFF4CAF50.toInt()
            )
            
            // 显示分类
            tvCategory.text = AccountRecord.getCategoryName(record.category)
            
            // 显示备注（为空时显示"无"）
            tvRemark.text = if (record.remark.isBlank()) "无" else record.remark
            
            // 格式化日期
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
            tvDate.text = dateFormat.format(java.util.Date(record.date))
            
            // 点击事件
            itemView.setOnClickListener {
                onItemClick(record)
            }
        }
    }

    /**
     * DiffUtil 回调，用于高效更新列表
     */
    private class DiffCallback : DiffUtil.ItemCallback<AccountRecord>() {
        override fun areItemsTheSame(oldItem: AccountRecord, newItem: AccountRecord): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AccountRecord, newItem: AccountRecord): Boolean {
            return oldItem == newItem
        }
    }
}
