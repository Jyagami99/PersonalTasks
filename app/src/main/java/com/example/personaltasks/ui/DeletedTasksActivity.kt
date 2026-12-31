package com.example.personaltasks.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.personaltasks.R
import com.example.personaltasks.adapter.DeletedTaskAdapter
import com.example.personaltasks.controller.TaskController
import com.example.personaltasks.model.Constant
import com.example.personaltasks.model.Task
import kotlinx.coroutines.launch

class DeletedTasksActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var taskAdapter: DeletedTaskAdapter
    private val taskController by lazy { TaskController() }
    private val deletedTasks = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deleted_tasks)
        recyclerView = findViewById(R.id.recyclerViewDeleted)
        recyclerView.layoutManager = LinearLayoutManager(this)

        taskAdapter = DeletedTaskAdapter(
            deletedTasks,
            onItemClick = ::showTaskDetails,
            onItemLongClick = ::showContextMenu
        )
        recyclerView.adapter = taskAdapter
        loadDeletedTasks()
    }

    private fun loadDeletedTasks() {
        lifecycleScope.launch {
            runCatching { taskController.retrieveTasks(deleted = true) }
                .onSuccess { tasks ->
                    deletedTasks.clear()
                    deletedTasks.addAll(tasks)
                    taskAdapter.notifyDataSetChanged()
                }
                .onFailure { showError(it) }
        }
    }

    private fun showTaskDetails(task: Task) {
        startActivity(Intent(this, TaskFormActivity::class.java).apply {
            putExtra(Constant.EXTRA_TASK, task)
            putExtra(Constant.EXTRA_ACTION, Constant.ACTION_DETAILS)
        })
    }

    private fun showContextMenu(view: View, task: Task) {
        PopupMenu(this, view).apply {
            menuInflater.inflate(R.menu.deleted_task_menu, menu)
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.menu_restore -> restoreTask(task)
                    R.id.menu_details -> showTaskDetails(task)
                }
                true
            }
        }.show()
    }

    private fun restoreTask(task: Task) {
        lifecycleScope.launch {
            runCatching { taskController.restoreTask(task) }
                .onSuccess {
                    Toast.makeText(this@DeletedTasksActivity, R.string.task_restored, Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                }
                .onFailure { showError(it) }
        }
    }

    private fun showError(error: Throwable) {
        Toast.makeText(
            this,
            error.localizedMessage ?: getString(R.string.error),
            Toast.LENGTH_LONG
        ).show()
    }
}
