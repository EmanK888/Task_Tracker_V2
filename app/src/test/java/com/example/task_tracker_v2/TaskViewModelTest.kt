package com.example.task_tracker_v2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeTaskRepository
    private lateinit var viewModel: TaskViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeTaskRepository()
        viewModel = TaskViewModel(fakeRepository.asRepository())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addTask_callsRepositoryOnce() = runTest {
        val task = Task(title = "Study Kotlin", dueDate = "15/03/2026")

        viewModel.AddTask(task)
        advanceUntilIdle()

        assertEquals(1, fakeRepository.addedTasks.size)
        assertEquals(task, fakeRepository.addedTasks.first())
    }

    @Test
    fun emptyTitle_isRejected() = runTest {
        val taskWithEmptyTitle = Task(title = "", dueDate = "15/03/2026")

        viewModel.AddTask(taskWithEmptyTitle)
        advanceUntilIdle()

        assertEquals(0, fakeRepository.addedTasks.size)
    }

    private class FakeTaskRepository {
        val addedTasks = mutableListOf<Task>()
        val flow: Flow<List<Task>> = flowOf(emptyList())

        fun asRepository(): TaskRepository {
            return object : TaskRepository(DummyTaskDao()) {
                override val AllTasks: Flow<List<Task>> = flow
                override suspend fun AddTask(task: Task) {
                    addedTasks.add(task)
                }
            }
        }
    }

    private class DummyTaskDao : TaskDao {
        override fun getAllTasks(): Flow<List<Task>> = flowOf(emptyList())
        override suspend fun getTaskById(id: Int): Task? = null
        override suspend fun insertTask(task: Task) {}
        override suspend fun updateTask(task: Task) {}
        override suspend fun deleteTask(task: Task) {}
    }
}