package me.robert

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.callloging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import me.robert.api.ApiException
import me.robert.api.ErrorResponse
import me.robert.db.DatabaseFactory
import me.robert.instruments.InMemoryInstrumentRepository
import me.robert.instruments.InstrumentService
import me.robert.instruments.InstrumentsTable
import me.robert.instruments.PostgresInstrumentRepository
import me.robert.instruments.instrumentRoutes
import org.slf4j.event.Level

fun Application.module() {
    val config = environment.config

    install(CallLogging) { level = Level.INFO }
    install(ContentNegotiation) { json() }

    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(
                cause.status,
                ErrorResponse(cause.code, cause.message, cause.details)
            )
        }
        exception<Throwable> { call, cause ->
            call.respond(
                io.ktor.http.HttpStatusCode.InternalServerError,
                ErrorResponse("INTERNAL_ERROR", cause.message ?: "Unexpected error")
            )
        }
    }

    val jwtSecret = config.propertyOrNull("jwt.secret")?.getString() ?: "dev-secret"
    val jwtIssuer = config.propertyOrNull("jwt.issuer")?.getString() ?: "dev-issuer"

    authentication {
        jwt("auth-jwt") {
            verifier(JWT.require(Algorithm.HMAC256(jwtSecret)).withIssuer(jwtIssuer).build())
            validate { credential ->
                if (credential.payload.getClaim("userId").asString() != null) JWTPrincipal(credential.payload)
                else null
            }
        }
    }

    val database = DatabaseFactory.init(config)
    if (database != null) {
        // ИЗМЕНЕНО: убран arrayOf(), теперь передаем таблицу напрямую
        DatabaseFactory.autoMigrateIfEnabled(config, database, InstrumentsTable)
    }

    val instrumentRepository = if (database != null) {
        PostgresInstrumentRepository(database)
    } else {
        InMemoryInstrumentRepository()
    }
    val instrumentService = InstrumentService(instrumentRepository)

    routing {
        get("/") { call.respondText("Instruments service is running") }
        instrumentRoutes(instrumentService)
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")
    }
}