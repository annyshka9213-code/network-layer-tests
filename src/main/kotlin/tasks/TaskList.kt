package tasks

class TaskList(private val storage: TaskStorage) {
    fun add(title: String): Task = storage.insert(Task(title = title))

    fun titles(): List<String> = storage.findAll().map { it.title }

    fun rename(id: Long, title: String) {
        storage.update(Task(id = id, title = title))
    }

    fun remove(id: Long) {
        storage.delete(id)
    }
}
