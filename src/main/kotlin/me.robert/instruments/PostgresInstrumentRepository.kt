package me.robert.instruments

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.OrOp
import org.jetbrains.exposed.sql.Query
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.like
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

class PostgresInstrumentRepository(private val database: Database) : InstrumentRepository {
    override fun search(
        query: String?,
        type: InstrumentType?,
        sort: InstrumentSort?,
        direction: SortDirection,
        limit: Int,
        offset: Int
    ): InstrumentSearchResult = transaction(database) {
        val filtered = buildFilteredQuery(query, type)
        val total = filtered.count().toInt()

        val order = if (direction == SortDirection.DESC) SortOrder.DESC else SortOrder.ASC
        val sorted = when (sort) {
            InstrumentSort.CHANGE -> filtered.orderBy(InstrumentsTable.dayChangePercent, order)
            InstrumentSort.VOLUME -> filtered.orderBy(InstrumentsTable.volume, order)
            InstrumentSort.POPULAR -> filtered.orderBy(InstrumentsTable.popularityScore, order)
            InstrumentSort.NAME -> filtered.orderBy(InstrumentsTable.name, order)
            InstrumentSort.TICKER -> filtered.orderBy(InstrumentsTable.ticker, order)
            null -> filtered.orderBy(InstrumentsTable.ticker, SortOrder.ASC)
        }

        val items = sorted.limit(limit, offset.toLong()).map { row ->
            Instrument(
                id = row[InstrumentsTable.id],
                ticker = row[InstrumentsTable.ticker],
                name = row[InstrumentsTable.name],
                type = parseType(row[InstrumentsTable.type]),
                currency = row[InstrumentsTable.currency],
                lotSize = row[InstrumentsTable.lotSize],
                lastPrice = row[InstrumentsTable.lastPrice],
                dayChangePercent = row[InstrumentsTable.dayChangePercent],
                volume = row[InstrumentsTable.volume],
                popularityScore = row[InstrumentsTable.popularityScore]
            )
        }

        InstrumentSearchResult(items = items, total = total)
    }

    override fun findById(id: String): Instrument? = transaction(database) {
        InstrumentsTable.select { InstrumentsTable.id eq id }.firstOrNull()?.let { row ->
            Instrument(
                id = row[InstrumentsTable.id],
                ticker = row[InstrumentsTable.ticker],
                name = row[InstrumentsTable.name],
                type = parseType(row[InstrumentsTable.type]),
                currency = row[InstrumentsTable.currency],
                lotSize = row[InstrumentsTable.lotSize],
                lastPrice = row[InstrumentsTable.lastPrice],
                dayChangePercent = row[InstrumentsTable.dayChangePercent],
                volume = row[InstrumentsTable.volume],
                popularityScore = row[InstrumentsTable.popularityScore]
            )
        }
    }

    private fun buildFilteredQuery(query: String?, type: InstrumentType?): Query {
        // Начинаем с базового запроса
        val conditions = mutableListOf<Op<Boolean>>()

        if (!query.isNullOrBlank()) {
            val pattern = "%" + query.trim() + "%"
            val searchCondition = OrOp(
                listOf(
                    InstrumentsTable.ticker like pattern,
                    InstrumentsTable.name like pattern
                )
            )
            conditions.add(searchCondition)
        }

        if (type != null) {
            val typeCondition = InstrumentsTable.type eq type.toDbValue()
            conditions.add(typeCondition)
        }

        // Применяем условия
        return if (conditions.isEmpty()) {
            InstrumentsTable.selectAll()
        } else if (conditions.size == 1) {
            InstrumentsTable.select { conditions[0] }
        } else {
            // Комбинируем все условия через AND
            val finalCondition = conditions.reduce { acc, op -> acc and op }
            InstrumentsTable.select { finalCondition }
        }
    }

    private fun InstrumentType.toDbValue(): String = when (this) {
        InstrumentType.STOCK -> "stock"
        InstrumentType.BOND -> "bond"
    }

    private fun parseType(raw: String): InstrumentType = when (raw.lowercase()) {
        "stock" -> InstrumentType.STOCK
        "bond" -> InstrumentType.BOND
        else -> InstrumentType.STOCK
    }
}