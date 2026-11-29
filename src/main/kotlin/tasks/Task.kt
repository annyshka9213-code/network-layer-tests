package tasks

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Long? = null,
    val title: String,
)
