package com.example.personaltasks.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.personaltasks.R
import com.example.personaltasks.databinding.ActivityTaskFormBinding
import com.example.personaltasks.model.Constant
import com.example.personaltasks.model.Task
import com.example.personaltasks.model.TaskPriority
import com.example.personaltasks.model.TaskStatus
import java.time.LocalDate
import java.util.Calendar

class TaskFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskFormBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarIn.toolbar)

        val action = intent.getStringExtra(Constant.EXTRA_ACTION)
        val existingTask = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Constant.EXTRA_TASK, Task::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Task>(Constant.EXTRA_TASK)
        }

        supportActionBar?.subtitle = when {
            intent.getBooleanExtra(Constant.EXTRA_VIEW_TASK, false) || action == Constant.ACTION_DETAILS ->
                getString(R.string.task_details)
            existingTask != null -> getString(R.string.edit_task)
            else -> getString(R.string.new_task)
        }

        val priorities = TaskPriority.entries.map { it.value }
        binding.prioritySpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        existingTask?.let { task ->
            binding.inputTitle.setText(task.title)
            binding.inputDescription.setText(task.description)
            binding.inputDeadline.setText(task.deadline)
            binding.inputStatus.setText(task.status)
            binding.prioritySpinner.setSelection(
                priorities.indexOf(TaskPriority.from(task.priority).value).coerceAtLeast(0)
            )
        }

        binding.inputDeadline.setOnClickListener {
            val initialDate = runCatching {
                binding.inputDeadline.text.toString().takeIf(String::isNotBlank)?.let(LocalDate::parse)
            }.getOrNull() ?: LocalDate.now()

            DatePickerDialog(
                this,
                { _, year, month, day ->
                    binding.inputDeadline.setText("%04d-%02d-%02d".format(year, month + 1, day))
                },
                initialDate.year,
                initialDate.monthValue - 1,
                initialDate.dayOfMonth
            ).show()
        }

        val viewOnly = intent.getBooleanExtra(Constant.EXTRA_VIEW_TASK, false) ||
            action == Constant.ACTION_DETAILS
        if (viewOnly) {
            binding.inputTitle.isEnabled = false
            binding.inputDescription.isEnabled = false
            binding.inputDeadline.isEnabled = false
            binding.inputStatus.isEnabled = false
            binding.prioritySpinner.isEnabled = false
            binding.btnSave.visibility = View.GONE
            binding.btnCancel.text = getString(R.string.back)
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        }

        binding.btnSave.setOnClickListener {
            val title = binding.inputTitle.text.toString().trim()
            val description = binding.inputDescription.text.toString().trim()
            val deadline = binding.inputDeadline.text.toString().trim()
            val status = binding.inputStatus.text.toString().trim()
            val selectedPriority = binding.prioritySpinner.selectedItem?.toString()
                ?: TaskPriority.MEDIUM.value

            if (title.isBlank()) {
                binding.inputTitle.error = getString(R.string.title_required)
                return@setOnClickListener
            }
            if (deadline.isNotBlank() && runCatching { LocalDate.parse(deadline) }.isFailure) {
                binding.inputDeadline.error = getString(R.string.invalid_date)
                return@setOnClickListener
            }

            val task = Task(
                id = existingTask?.id.orEmpty(),
                title = title,
                description = description,
                deadline = deadline,
                status = TaskStatus.from(status).value,
                deleted = existingTask?.deleted ?: false,
                priority = TaskPriority.from(selectedPriority).value
            )
            setResult(RESULT_OK, Intent().putExtra(Constant.EXTRA_TASK, task))
            finish()
        }

        binding.btnCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
