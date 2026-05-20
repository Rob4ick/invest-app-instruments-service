package me.robert.instruments

interface InstrumentRepository {
    fun search(
        query: String?,
        type: InstrumentType?,
        sort: InstrumentSort?,
        direction: SortDirection,
        limit: Int,
        offset: Int
    ): InstrumentSearchResult
    fun findById(id: String): Instrument?
}

data class InstrumentSearchResult(
    val items: List<Instrument>,
    val total: Int
)

class InMemoryInstrumentRepository : InstrumentRepository {
    private val instruments = listOf(
        Instrument(
            id = "SBER",
            ticker = "SBER",
            name = "Sberbank",
            type = InstrumentType.STOCK,
            currency = "RUB",
            lotSize = 10,
            lastPrice = 270.45,
            dayChangePercent = -0.42,
            volume = 182_340_000,
            popularityScore = 95
        ),
        Instrument(
            id = "GAZP",
            ticker = "GAZP",
            name = "Gazprom",
            type = InstrumentType.STOCK,
            currency = "RUB",
            lotSize = 10,
            lastPrice = 167.3,
            dayChangePercent = 1.12,
            volume = 145_210_000,
            popularityScore = 88
        ),
        Instrument(
            id = "YNDX",
            ticker = "YNDX",
            name = "Yandex",
            type = InstrumentType.STOCK,
            currency = "RUB",
            lotSize = 1,
            lastPrice = 4115.0,
            dayChangePercent = 0.55,
            volume = 24_500_000,
            popularityScore = 91
        ),
        Instrument(
            id = "LKOH",
            ticker = "LKOH",
            name = "Lukoil",
            type = InstrumentType.STOCK,
            currency = "RUB",
            lotSize = 1,
            lastPrice = 7298.0,
            dayChangePercent = -0.18,
            volume = 36_120_000,
            popularityScore = 84
        ),
        Instrument(
            id = "SU26238RMFS7",
            ticker = "SU26238RMFS7",
            name = "OFZ 26238",
            type = InstrumentType.BOND,
            currency = "RUB",
            lotSize = 1,
            lastPrice = 98.75,
            dayChangePercent = 0.05,
            volume = 6_800_000,
            popularityScore = 52
        ),
        Instrument(
            id = "SU26244RMFS1",
            ticker = "SU26244RMFS1",
            name = "OFZ 26244",
            type = InstrumentType.BOND,
            currency = "RUB",
            lotSize = 1,
            lastPrice = 101.2,
            dayChangePercent = -0.02,
            volume = 5_400_000,
            popularityScore = 49
        ),
        Instrument(
            id = "RU000A101X53",
            ticker = "RU000A101X53",
            name = "Gazprom Neft 001P-06R",
            type = InstrumentType.BOND,
            currency = "RUB",
            lotSize = 1,
            lastPrice = 102.9,
            dayChangePercent = 0.01,
            volume = 3_900_000,
            popularityScore = 41
        ),
        Instrument(
            id = "VTBR",
            ticker = "VTBR",
            name = "VTB",
            type = InstrumentType.STOCK,
            currency = "RUB",
            lotSize = 10000,
            lastPrice = 0.024,
            dayChangePercent = -0.3,
            volume = 220_000_000,
            popularityScore = 92
        )
    )

    override fun search(
        query: String?,
        type: InstrumentType?,
        sort: InstrumentSort?,
        direction: SortDirection,
        limit: Int,
        offset: Int
    ): InstrumentSearchResult {
        val normalizedQuery = query?.trim()?.lowercase()

        val filtered = instruments.filter { instrument ->
            val matchesQuery = normalizedQuery.isNullOrEmpty() ||
                instrument.ticker.lowercase().contains(normalizedQuery) ||
                instrument.name.lowercase().contains(normalizedQuery)
            val matchesType = type == null || instrument.type == type
            matchesQuery && matchesType
        }

        val comparator = when (sort) {
            InstrumentSort.CHANGE -> compareBy<Instrument> { it.dayChangePercent ?: 0.0 }
            InstrumentSort.VOLUME -> compareBy<Instrument> { it.volume ?: 0L }
            InstrumentSort.POPULAR -> compareBy<Instrument> { it.popularityScore ?: 0 }
            InstrumentSort.NAME -> compareBy<Instrument> { it.name }
            InstrumentSort.TICKER -> compareBy<Instrument> { it.ticker }
            null -> compareBy<Instrument> { it.ticker }
        }

        val sorted = if (direction == SortDirection.DESC) {
            filtered.sortedWith(comparator.reversed())
        } else {
            filtered.sortedWith(comparator)
        }

        val total = sorted.size
        val items = sorted.drop(offset).take(limit)

        return InstrumentSearchResult(items = items, total = total)
    }

    override fun findById(id: String): Instrument? = instruments.firstOrNull { it.id == id }
}
