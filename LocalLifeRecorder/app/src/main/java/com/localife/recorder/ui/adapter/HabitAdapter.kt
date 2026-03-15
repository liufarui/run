package com.localife.recorder.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.localife.recorder.R
import com.localife.recorder.data.entity.Habit

/**
 * 习惯列表适配器（带打卡状态）
 */
class HabitAdapter(
    private val onItemClick: (Habit) -> Unit,
    private val onCheckInClick: (Habit) -> Unit,
    private val onDeleteClick: (Habit) -> Unit
) : ListAdapter<HabitWithStatus, HabitAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHabitName: TextView = itemView.findViewById(R.id.tv_habit_name)
        private val tvConsecutiveDays: TextView = itemView.findViewById(R.id.tv_consecutive_days)
        private val btnCheckIn: Button = itemView.findViewById(R.id.btn_check_in)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete)

        fun bind(habitWithStatus: HabitWithStatus) {
            val habit = habitWithStatus.habit
            
            // 显示习惯名称
            tvHabitName.text = habit.name
            
            // 显示连续天数
            tvConsecutiveDays.text = "连续打卡：${habitWithStatus.consecutiveDays}天"
            
            // 设置打卡按钮状态
            if (habitWithStatus.isTodayChecked) {
                btnCheckIn.text = "已打卡"
                btnCheckIn.isEnabled = false
                btnCheckIn.setBackgroundColor(0xFF4CAF50.toInt()) // 绿色
            } else {
                btnCheckIn.text = "打卡"
                btnCheckIn.isEnabled = true
                btnCheckIn.setBackgroundColor(0xFF2196F3.toInt()) // 蓝色
            }
            
            // 打卡按钮点击
            btnCheckIn.setOnClickListener {
                onCheckInClick(habit)
            }
            
            // 删除按钮点击
            btnDelete.setOnClickListener {
                onDeleteClick(habit)
            }
            
            // 卡片点击
            itemView.setOnClickListener {
                onItemClick(habit)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<HabitWithStatus>() {
        override fun areItemsTheSame(oldItem: HabitWithStatus, newItem: HabitWithStatus): Boolean {
            return oldItem.habit.id == newItem.habit.id
        }

        override fun areContentsTheSame(oldItem: HabitWithStatus, newItem: HabitWithStatus): Boolean {
            return oldItem == newItem
        }
    }
}

/**
 * 习惯与状态的组合数据类
 */
data class HabitWithStatus(
    val habit: Habit,
    val consecutiveDays: Int = 0,
    val isTodayChecked: Boolean = false
)
