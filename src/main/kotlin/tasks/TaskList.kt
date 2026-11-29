package tasks

class TaskList(private val storage: TaskStorage) {
    fun add(title: String): Task = storage.insert(Task(title = title))

    fun titles(): List<String> = storage.findAll().map { it.title }

    fun remove(id: Long) {
        storage.delete(id)
    }
}
