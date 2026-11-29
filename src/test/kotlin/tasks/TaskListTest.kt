package tasks

import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@Epic("Локальный слой")
@Feature("Список задач")
class TaskListTest {
    private val storage = mock<TaskStorage>()
    private val taskList = TaskList(storage)

    @Test
    fun `add passes the task to storage`() {
        whenever(storage.insert(any())).thenAnswer { invocation ->
            val task = invocation.getArgument<Task>(0)
            task.copy(id = 7)
        }

        val saved = taskList.add("Купить молоко")

        val captor = argumentCaptor<Task>()
        verify(storage).insert(captor.capture())
        assertEquals("Купить молоко", captor.firstValue.title)
        assertEquals(7, saved.id)
    }

    @Test
    fun `titles come from stored tasks`() {
        whenever(storage.findAll()).thenReturn(
            listOf(Task(id = 1, title = "Первая"), Task(id = 2, title = "Вторая")),
        )

        assertEquals(listOf("Первая", "Вторая"), taskList.titles())
    }

    @Test
    fun `rename updates the stored task`() {
        taskList.rename(4, "Новое название")

        verify(storage).update(Task(id = 4, title = "Новое название"))
    }

    @Test
    fun `remove deletes the task by id`() {
        taskList.remove(4)

        verify(storage).delete(4)
    }
}
