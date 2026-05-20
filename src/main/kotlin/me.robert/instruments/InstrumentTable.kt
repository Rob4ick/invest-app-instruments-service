package me.robert.instruments

import org.jetbrains.exposed.sql.Table

object InstrumentsTable : Table("instruments") {
    val id = varchar("id", 64)
    val ticker = varchar("ticker", 32)
    val name = varchar("name", 256)
    val type = varchar("type", 16)
    val currency = varchar("currency", 8)
    val lotSize = integer("lot_size")
    val lastPrice = double("last_price").nullable()
    val dayChangePercent = double("day_change_percent").nullable()
    val volume = long("volume").nullable()
    val popularityScore = integer("popularity_score").nullable()

    override val primaryKey = PrimaryKey(id)
}

