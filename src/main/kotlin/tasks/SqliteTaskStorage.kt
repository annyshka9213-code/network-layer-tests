package tasks

import java.sql.Connection
import java.sql.DriverManager

class SqliteTaskStorage(private val connection: Connection) : TaskStorage {
    init {
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL
                )
                """.trimIndent(),
            )
        }
    }

    override fun insert(task: Task): Task {
        connection.prepareStatement(
            "INSERT INTO tasks(title) VALUES (?)",
            java.sql.Statement.RETURN_GENERATED_KEYS,
        ).use { statement ->
            statement.setString(1, task.title)
            statement.executeUpdate()
            statement.generatedKeys.use { keys ->
                keys.next()
                return task.copy(id = keys.getLong(1))
            }
        }
    }

    override fun findAll(): List<Task> {
        connection.createStatement().use { statement ->
            statement.executeQuery("SELECT id, title FROM tasks ORDER BY id").use { rows ->
                val tasks = mutableListOf<Task>()
                while (rows.next()) {
                    tasks += Task(id = rows.getLong("id"), title = rows.getString("title"))
                }
                return tasks
            }
        }
    }

    override fun update(task: Task) {
        connection.prepareStatement("UPDATE tasks SET title = ? WHERE id = ?").use { statement ->
            statement.setString(1, task.title)
            statement.setLong(2, task.id!!)
            statement.executeUpdate()
        }
    }

    override fun delete(id: Long) {
        connection.prepareStatement("DELETE FROM tasks WHERE id = ?").use { statement ->
            statement.setLong(1, id)
            statement.executeUpdate()
        }
    }

    companion object {
        fun inMemory(): SqliteTaskStorage {
            return SqliteTaskStorage(DriverManager.getConnection("jdbc:sqlite::memory:"))
        }
    }
}
