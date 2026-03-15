package com.localife.recorder.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.localife.recorder.R
import com.localife.recorder.data.entity.Habit
import com.localife.recorder.data.repository.HabitRepository
import com.localife.recorder.ui.adapter.HabitAdapter
import com.localife.recorder.ui.adapter.HabitWithStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * 习惯打卡模块 Fragment
 */
class HabitFragment : Fragment() {
    
    companion object {
        private var repository: HabitRepository? = null
        
        /**
         * 创建 Fragment 实例并注入 Repository
         */
        fun newInstance(repo: HabitRepository): HabitFragment {
            repository = repo
            return HabitFragment()
        }
    }
    
    private lateinit var rvHabits: RecyclerView
    private lateinit var btnAddHabit: Button
    
    private lateinit var adapter: HabitAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()
    }
    
    private fun initViews(view: View) {
        rvHabits = view.findViewById(R.id.rv_habits)
        btnAddHabit = view.findViewById(R.id.btn_add_habit)
    }
    
    private fun setupRecyclerView() {
        adapter = HabitAdapter(
            onItemClick = { _ ->
                // 点击习惯，可以查看详情（简化版本暂不实现）
            },
            onCheckInClick = { habit ->
                performCheckIn(habit)
            },
            onDeleteClick = { habit ->
                showDeleteConfirmDialog(habit)
            }
        )
        
        rvHabits.layoutManager = LinearLayoutManager(requireContext())
        rvHabits.adapter = adapter
    }
    
    /**
     * 刷新列表数据
     */
    private fun refreshData() {
        lifecycleScope.launch {
            repository?.allHabits?.collectLatest { habits ->
                // 为每个习惯加载状态（在 IO 线程）
                val habitsWithStatus = withContext(Dispatchers.IO) {
                    habits.map { habit ->
                        val consecutiveDays = repository?.getConsecutiveDays(habit.id) ?: 0
                        val isTodayChecked = isTodayChecked(habit.id)
                        HabitWithStatus(habit, consecutiveDays, isTodayChecked)
                    }
                }
                adapter.submitList(habitsWithStatus)
            }
        }
    }
    
    private fun setupListeners() {
        btnAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    private fun loadData() {
        // 初始加载一次数据
        refreshData()
    }
    
    /**
     * 检查今日是否已打卡
     */
    private suspend fun isTodayChecked(habitId: Long): Boolean {
        val calendar = Calendar.getInstance()
        val startOfDay = getStartOfDay(calendar)
        val endOfDay = getEndOfDay(calendar)
        return repository?.isTodayChecked(habitId, startOfDay, endOfDay) == true
    }
    
    /**
     * 执行打卡操作
     */
    private fun performCheckIn(habit: Habit) {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            val startOfDay = getStartOfDay(calendar)
            val endOfDay = getEndOfDay(calendar)
            
            // 再次检查是否已打卡
            val alreadyChecked = repository?.isTodayChecked(habit.id, startOfDay, endOfDay)
            if (alreadyChecked == true) {
                Toast.makeText(requireContext(), R.string.already_checked_today, Toast.LENGTH_SHORT).show()
                return@launch
            }
            
            // 执行打卡
            repository?.checkIn(habit.id, System.currentTimeMillis())
            Toast.makeText(requireContext(), R.string.check_in_success, Toast.LENGTH_SHORT).show()
            
            // 刷新列表显示最新状态
            refreshData()
        }
    }
    
    /**
     * 显示删除确认对话框
     */
    private fun showDeleteConfirmDialog(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("删除习惯")
            .setMessage("确定要删除习惯\"${habit.name}\"吗？打卡记录也将一并删除。")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    repository?.deleteHabit(habit)
                    Toast.makeText(requireContext(), R.string.delete_success, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    /**
     * 显示添加习惯对话框
     */
    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_habit, null)
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        val etHabitName: EditText = dialogView.findViewById(R.id.et_habit_name)
        val btnSave: Button = dialogView.findViewById(R.id.btn_save)
        val btnCancel: Button = dialogView.findViewById(R.id.btn_cancel)
        
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        btnSave.setOnClickListener {
            val habitName = etHabitName.text.toString().trim()
            if (habitName.isEmpty()) {
                Toast.makeText(requireContext(), R.string.please_input_habit_name, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val habit = Habit(
                name = habitName,
                frequency = Habit.FREQUENCY_DAILY,
                createDate = System.currentTimeMillis()
            )
            
            lifecycleScope.launch {
                repository?.insertHabit(habit)
                Toast.makeText(requireContext(), R.string.save_success, Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        
        dialog.show()
    }
    
    /**
     * 获取当日起始时间戳
     */
    private fun getStartOfDay(calendar: Calendar): Long {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * 获取当日结束时间戳
     */
    private fun getEndOfDay(calendar: Calendar): Long {
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}
