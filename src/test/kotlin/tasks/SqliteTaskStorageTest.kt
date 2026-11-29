package tasks

import io.qameta.allure.Epic
import io.qameta.allure.Feature
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

@Epic("Локальный слой")
@Feature("SQLite")
class SqliteTaskStorageTest {
    @Test
    fun `saves lists updates and deletes tasks in sqlite`() {
        val storage = SqliteTaskStorage.inMemory()

        val first = storage.insert(Task(title = "Проверить API"))
        val second = storage.insert(Task(title = "Написать отчёт"))

        assertEquals(listOf(first, second), storage.findAll())

        val renamed = second.copy(title = "Отчёт готов")
        storage.update(renamed)
        assertEquals(listOf(first, renamed), storage.findAll())

        storage.delete(first.id!!)
        assertEquals(listOf(renamed), storage.findAll())
    }
}
