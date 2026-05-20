package me.robert.instruments

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InstrumentRoutesTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun listInstrumentsDefaults() = testApplication {
        environment {
            config = MapApplicationConfig("ktor.application.modules.0" to "me.robert.ApplicationKt.module")
        }

        val response = client.get("/instruments")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = json.decodeFromString<InstrumentListResponse>(response.bodyAsText())
        assertTrue(body.items.isNotEmpty())
        assertEquals(0, body.offset)
    }

    @Test
    fun listInstrumentsFilterByType() = testApplication {
        environment {
            config = MapApplicationConfig("ktor.application.modules.0" to "me.robert.ApplicationKt.module")
        }

        val response = client.get("/instruments?type=bond")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = json.decodeFromString<InstrumentListResponse>(response.bodyAsText())
        assertTrue(body.items.all { it.type == InstrumentType.BOND })
    }

    @Test
    fun getInstrumentByIdNotFound() = testApplication {
        environment {
            config = MapApplicationConfig("ktor.application.modules.0" to "me.robert.ApplicationKt.module")
        }

        val response = client.get("/instruments/UNKNOWN")

        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}
