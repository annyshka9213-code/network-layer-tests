package tasks

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class TaskApi(
    private val baseUrl: HttpUrl,
    private val client: OkHttpClient = OkHttpClient(),
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val jsonType = "application/json".toMediaType()

    fun getTasks(): List<Task> {
        val request = Request.Builder().url(tasksUrl()).get().build()
        return execute(request) { body ->
            json.decodeFromString(body)
        }
    }

    fun create(title: String): Task {
        val payload = json.encodeToString(Task(title = title))
        val request = Request.Builder()
            .url(tasksUrl())
            .post(payload.toRequestBody(jsonType))
            .build()
        return execute(request) { body ->
            json.decodeFromString(body)
        }
    }

    fun update(id: Long, title: String): Task {
        val payload = json.encodeToString(Task(title = title))
        val request = Request.Builder()
            .url(taskUrl(id))
            .put(payload.toRequestBody(jsonType))
            .build()
        return execute(request) { body ->
            json.decodeFromString(body)
        }
    }

    fun delete(id: Long) {
        val request = Request.Builder()
            .url(taskUrl(id))
            .delete()
            .build()
        execute(request) { }
    }

    private fun tasksUrl(): HttpUrl = baseUrl.newBuilder().addPathSegment("tasks").build()

    private fun taskUrl(id: Long): HttpUrl = tasksUrl().newBuilder().addPathSegment(id.toString()).build()

    private fun <T> execute(request: Request, parse: (String) -> T): T {
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                error("${request.method} ${request.url} вернул ${response.code}: $body")
            }
            return parse(body)
        }
    }
}
