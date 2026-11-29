package tasks

interface TaskStorage {
    fun insert(task: Task): Task
    fun findAll(): List<Task>
    fun update(task: Task)
    fun delete(id: Long)
}
