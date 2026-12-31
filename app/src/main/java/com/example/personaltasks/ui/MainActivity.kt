package com.example.personaltasks.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personaltasks.R
import com.example.personaltasks.adapter.TaskRvAdapter
import com.example.personaltasks.controller.TaskController
import com.example.personaltasks.databinding.ActivityMainBinding
import com.example.personaltasks.model.Constant
import com.example.personaltasks.model.Task
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), OnTaskClickListener {
    private lateinit var binding: ActivityMainBinding
    private val taskList = mutableListOf<Task>()
    private lateinit var taskAdapter: TaskRvAdapter
    private lateinit var formLauncher: ActivityResultLauncher<Intent>
    private lateinit var deletedLauncher: ActivityResultLauncher<Intent>
    private val taskController by lazy { TaskController() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarIn.toolbar)
        supportActionBar?.subtitle = getString(R.string.task_list)

        taskAdapter = TaskRvAdapter(this)
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }

        formLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val returnedTask = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    result.data?.getParcelableExtra(Constant.EXTRA_TASK, Task::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    result.data?.getParcelableExtra<Task>(Constant.EXTRA_TASK)
                }
                returnedTask?.let(::saveTask)
            }
        }

        deletedLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) loadTasks()
        }

        loadTasks()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.menu_new_task -> {
            openForm(null, Constant.ACTION_NEW)
            true
        }
        R.id.menu_deleted_tasks -> {
            deletedLauncher.launch(Intent(this, DeletedTasksActivity::class.java))
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun openForm(task: Task?, action: String) {
        val intent = Intent(this, TaskFormActivity::class.java).apply {
            putExtra(Constant.EXTRA_TASK, task)
            putExtra(Constant.EXTRA_ACTION, action)
        }
        formLauncher.launch(intent)
    }

    override fun onTaskClick(task: Task) {
        val intent = Intent(this, TaskFormActivity::class.java).apply {
            putExtra(Constant.EXTRA_TASK, task)
            putExtra(Constant.EXTRA_VIEW_TASK, true)
        }
        startActivity(intent)
    }

    override fun onEditClick(task: Task) = openForm(task, "EDIT")

    override fun onRemoveClick(task: Task) {
        lifecycleScope.launch {
            runCatching { taskController.deleteTask(task) }
                .onSuccess {
                    loadTasks()
                    Toast.makeText(this@MainActivity, R.string.task_removed, Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    Toast.makeText(
                        this@MainActivity,
                        it.localizedMessage ?: getString(R.string.error),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun saveTask(task: Task) {
        lifecycleScope.launch {
            runCatching {
                if (task.id.isBlank()) taskController.insertTask(task)
                else taskController.updateTask(task)
            }.onSuccess { loadTasks() }
                .onFailure {
                    Toast.makeText(
                        this@MainActivity,
                        it.localizedMessage ?: getString(R.string.error),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            runCatching { taskController.retrieveTasks(deleted = false) }
                .onSuccess { tasks ->
                    taskList.clear()
                    taskList.addAll(tasks)
                    taskAdapter.submitList(tasks)
                }
                .onFailure {
                    Toast.makeText(
                        this@MainActivity,
                        it.localizedMessage ?: getString(R.string.error),
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}
