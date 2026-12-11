package com.example.task_tracker_v2
import com.example.task_tracker_v2.Task
import com.example.task_tracker_v2.TaskDao
import kotlinx.coroutines.flow.Flow
open class TaskRepository(private val taskDao: TaskDao) {
open val AllTasks: Flow<List<Task>> = taskDao.getAllTasks()
   open suspend fun getTaskById(id: Int): Task? {
        return taskDao.getTaskById(id)
    }
   open suspend fun AddTask(task: Task){
        taskDao.insertTask(task)
    }
   open suspend fun UpdateTask(task: Task){
        taskDao.updateTask(task)
    }
   open suspend fun DeleteTask(task: Task){
        taskDao.deleteTask(task)
    }
}


