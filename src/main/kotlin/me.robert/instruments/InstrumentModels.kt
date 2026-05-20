package me.robert.instruments

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class InstrumentType {
    @SerialName("stock")
    STOCK,
    @SerialName("bond")
    BOND
}

enum class InstrumentSort {
    CHANGE,
    VOLUME,
    POPULAR,
    NAME,
    TICKER
}

enum class SortDirection {
    ASC,
    DESC
}

@Serializable
data class Instrument(
    val id: String,
    val ticker: String,
    val name: String,
    val type: InstrumentType,
    val currency: String,
    val lotSize: Int,
    val lastPrice: Double? = null,
    val dayChangePercent: Double? = null,
    val volume: Long? = null,
    val popularityScore: Int? = null
)

@Serializable
data class InstrumentListResponse(
    val items: List<Instrument>,
    val total: Int,
    val limit: Int,
    val offset: Int
)
