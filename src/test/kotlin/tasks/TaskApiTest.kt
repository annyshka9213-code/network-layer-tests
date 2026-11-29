package tasks

import io.qameta.allure.Epic
import io.qameta.allure.Feature
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@Epic("Сетевой слой")
@Feature("MockWebServer")
class TaskApiTest {
    private val server = MockWebServer()
    private lateinit var api: TaskApi

    @BeforeEach
    fun setUp() {
        server.start()
        api = TaskApi(server.url("/"))
    }

    @AfterEach
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `get returns tasks from the server`() {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""[{"id":1,"title":"Проверить GET"}]"""),
        )

        val tasks = api.getTasks()

        assertEquals(listOf(Task(id = 1, title = "Проверить GET")), tasks)
        val recorded = server.takeRequest()
        assertEquals("GET", recorded.method)
        assertEquals("/tasks", recorded.path)
    }

    @Test
    fun `create posts a task`() {
        server.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"id":3,"title":"Новая задача"}"""),
        )

        val created = api.create("Новая задача")

        assertEquals(Task(id = 3, title = "Новая задача"), created)
        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/tasks", recorded.path)
        assertEquals("""{"title":"Новая задача"}""", recorded.body.readUtf8())
    }

    @Test
    fun `update puts a new title`() {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"id":3,"title":"Новое название"}"""),
        )

        val updated = api.update(3, "Новое название")

        assertEquals(Task(id = 3, title = "Новое название"), updated)
        val recorded = server.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/tasks/3", recorded.path)
        assertEquals("""{"title":"Новое название"}""", recorded.body.readUtf8())
    }

    @Test
    fun `delete sends delete for the task id`() {
        server.enqueue(MockResponse().setResponseCode(204))

        api.delete(3)

        val recorded = server.takeRequest()
        assertEquals("DELETE", recorded.method)
        assertEquals("/tasks/3", recorded.path)
    }
}
