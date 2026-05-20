package me.robert.instruments

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import me.robert.api.ApiException

fun Route.instrumentRoutes(service: InstrumentService) {
    route("/instruments") {
        get {
            val query = call.request.queryParameters["query"]?.trim().orEmpty().ifBlank { null }
            val type = parseType(call.request.queryParameters["type"])
            val sort = parseSort(call.request.queryParameters["sort"])
            val direction = parseDirection(call.request.queryParameters["order"])
            val limit = call.readIntQuery("limit", 20, 1, 100)
            val offset = call.readIntQuery("offset", 0, 0, Int.MAX_VALUE)

            call.respond(service.search(query, type, sort, direction, limit, offset))
        }

        get("{id}") {
            val id = call.parameters["id"]?.trim().orEmpty()
            if (id.isBlank()) {
                throw ApiException(
                    HttpStatusCode.BadRequest,
                    code = "VALIDATION_ERROR",
                    message = "id is required",
                    details = mapOf("id" to "missing")
                )
            }

            val instrument = service.getById(id)
                ?: throw ApiException(
                    HttpStatusCode.NotFound,
                    code = "INSTRUMENT_NOT_FOUND",
                    message = "Instrument not found",
                    details = mapOf("id" to id)
                )

            call.respond(instrument)
        }
    }
}

private fun ApplicationCall.readIntQuery(name: String, default: Int, min: Int, max: Int): Int {
    val raw = request.queryParameters[name]?.trim()
    if (raw.isNullOrBlank()) return default

    val value = raw.toIntOrNull() ?: throw ApiException(
        HttpStatusCode.BadRequest,
        code = "VALIDATION_ERROR",
        message = "$name must be an integer",
        details = mapOf(name to raw)
    )

    if (value < min || value > max) {
        throw ApiException(
            HttpStatusCode.BadRequest,
            code = "VALIDATION_ERROR",
            message = "$name must be between $min and $max",
            details = mapOf(name to value.toString())
        )
    }

    return value
}

private fun parseType(raw: String?): InstrumentType? {
    val normalized = raw?.trim()?.lowercase() ?: return null
    if (normalized.isBlank()) return null

    return when (normalized) {
        "stock" -> InstrumentType.STOCK
        "bond" -> InstrumentType.BOND
        else -> throw ApiException(
            HttpStatusCode.BadRequest,
            code = "VALIDATION_ERROR",
            message = "type must be 'stock' or 'bond'",
            details = mapOf("type" to raw)
        )
    }
}

private fun parseSort(raw: String?): InstrumentSort? {
    val normalized = raw?.trim()?.lowercase() ?: return null
    if (normalized.isBlank()) return null

    return when (normalized) {
        "change" -> InstrumentSort.CHANGE
        "volume" -> InstrumentSort.VOLUME
        "popular" -> InstrumentSort.POPULAR
        "name" -> InstrumentSort.NAME
        "ticker" -> InstrumentSort.TICKER
        else -> throw ApiException(
            HttpStatusCode.BadRequest,
            code = "VALIDATION_ERROR",
            message = "sort must be one of: change, volume, popular, name, ticker",
            details = mapOf("sort" to raw)
        )
    }
}

private fun parseDirection(raw: String?): SortDirection {
    val normalized = raw?.trim()?.lowercase() ?: return SortDirection.ASC
    if (normalized.isBlank()) return SortDirection.ASC

    return when (normalized) {
        "asc" -> SortDirection.ASC
        "desc" -> SortDirection.DESC
        else -> throw ApiException(
            HttpStatusCode.BadRequest,
            code = "VALIDATION_ERROR",
            message = "order must be 'asc' or 'desc'",
            details = mapOf("order" to raw)
        )
    }
}
