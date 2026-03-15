package com.localife.recorder.ui.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.localife.recorder.R
import com.localife.recorder.data.entity.AccountRecord
import com.localife.recorder.data.repository.AccountRepository
import com.localife.recorder.ui.adapter.AccountRecordAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 极简记账模块 Fragment
 */
class AccountFragment : Fragment() {
    
    companion object {
        private var repository: AccountRepository? = null
        
        /**
         * 创建 Fragment 实例并注入 Repository
         */
        fun newInstance(repo: AccountRepository): AccountFragment {
            repository = repo
            return AccountFragment()
        }
    }
    
    private lateinit var rvRecords: RecyclerView
    private lateinit var tvMonthIncome: TextView
    private lateinit var tvMonthExpense: TextView
    private lateinit var btnAddRecord: Button
    
    private lateinit var adapter: AccountRecordAdapter
    private var selectedDate: Long = System.currentTimeMillis()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_account, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化视图
        initViews(view)
        
        // 设置列表
        setupRecyclerView()
        
        // 监听按钮点击
        setupListeners()
        
        // 加载数据
        loadData()
    }
    
    /**
     * 初始化视图控件
     */
    private fun initViews(view: View) {
        rvRecords = view.findViewById(R.id.rv_records)
        tvMonthIncome = view.findViewById(R.id.tv_month_income)
        tvMonthExpense = view.findViewById(R.id.tv_month_expense)
        btnAddRecord = view.findViewById(R.id.btn_add_record)
    }
    
    /**
     * 设置 RecyclerView
     */
    private fun setupRecyclerView() {
        adapter = AccountRecordAdapter { record ->
            // 点击记录项，可以显示详情或删除（简化版本暂不实现）
            Toast.makeText(requireContext(), "点击了：${record.remark}", Toast.LENGTH_SHORT).show()
        }
        
        rvRecords.layoutManager = LinearLayoutManager(requireContext())
        rvRecords.adapter = adapter
    }
    
    /**
     * 设置监听器
     */
    private fun setupListeners() {
        btnAddRecord.setOnClickListener {
            showAddRecordDialog()
        }
    }
    
    /**
     * 加载数据
     */
    private fun loadData() {
        // 获取当月起始和结束时间
        val calendar = Calendar.getInstance()
        val startOfMonth = getStartOfMonth(calendar)
        val endOfMonth = getEndOfMonth(calendar)
        
        lifecycleScope.launch {
            // 观察所有记录
            repository?.allRecords?.collectLatest { records ->
                adapter.submitList(records)
            }
        }
        
        lifecycleScope.launch {
            // 观察当月总收入，自动更新 UI
            repository?.getTotalIncome(startOfMonth, endOfMonth)?.collectLatest { income ->
                tvMonthIncome.text = "¥${String.format(Locale.CHINA, "%.2f", income ?: 0.0)}"
            }
        }
        
        lifecycleScope.launch {
            // 观察当月总支出，自动更新 UI
            repository?.getTotalExpense(startOfMonth, endOfMonth)?.collectLatest { expense ->
                tvMonthExpense.text = "¥${String.format(Locale.CHINA, "%.2f", expense ?: 0.0)}"
            }
        }
    }
    
    /**
     * 显示添加记账对话框
     */
    private fun showAddRecordDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_record, null)
        
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        
        val rgType: RadioGroup = dialogView.findViewById(R.id.rg_type)
        val etAmount: TextInputEditText = dialogView.findViewById(R.id.et_amount)
        val spinnerCategory: Spinner = dialogView.findViewById(R.id.spinner_category)
        val tvDate: TextView = dialogView.findViewById(R.id.tv_date)
        val etRemark: TextInputEditText = dialogView.findViewById(R.id.et_remark)
        val btnSave: Button = dialogView.findViewById(R.id.btn_save)
        val btnCancel: Button = dialogView.findViewById(R.id.btn_cancel)
        
        // 初始化分类选择器
        setupCategorySpinner(spinnerCategory)
        
        // 初始化日期
        selectedDate = System.currentTimeMillis()
        updateDateDisplay(tvDate)
        
        // 日期选择
        tvDate.setOnClickListener {
            showDatePicker { date ->
                selectedDate = date
                updateDateDisplay(tvDate)
            }
        }
        
        // 取消按钮
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        // 保存按钮
        btnSave.setOnClickListener {
            val amountStr = etAmount.text.toString().trim()
            if (amountStr.isEmpty()) {
                Toast.makeText(requireContext(), R.string.please_input_amount, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "请输入有效金额", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val type = if (rgType.checkedRadioButtonId == R.id.rb_income) {
                AccountRecord.TYPE_INCOME
            } else {
                AccountRecord.TYPE_EXPENSE
            }
            
            val category = when (spinnerCategory.selectedItemPosition) {
                0 -> AccountRecord.CATEGORY_DINING
                1 -> AccountRecord.CATEGORY_TRANSPORT
                2 -> AccountRecord.CATEGORY_SHOPPING
                else -> AccountRecord.CATEGORY_OTHER
            }
            
            val remark = etRemark.text.toString().trim()
            
            // 创建记录并保存
            val record = AccountRecord(
                amount = amount,
                type = type,
                category = category,
                date = selectedDate,
                remark = remark
            )
            
            lifecycleScope.launch {
                repository?.insert(record)
                Toast.makeText(requireContext(), R.string.save_success, Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        
        dialog.show()
    }
    
    /**
     * 设置分类选择器
     */
    private fun setupCategorySpinner(spinner: Spinner) {
        val categories = arrayOf("餐饮", "交通", "购物", "其他")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }
    
    /**
     * 显示日期选择器
     */
    private fun showDatePicker(onDateSelected: (Long) -> Unit) {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDate
        
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth, 0, 0, 0)
                onDateSelected(calendar.timeInMillis)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
    
    /**
     * 更新日期显示
     */
    private fun updateDateDisplay(tvDate: TextView) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        tvDate.text = "日期：${dateFormat.format(Date(selectedDate))}"
    }
    
    /**
     * 获取当月起始时间戳
     */
    private fun getStartOfMonth(calendar: Calendar): Long {
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * 获取当月结束时间戳
     */
    private fun getEndOfMonth(calendar: Calendar): Long {
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}
