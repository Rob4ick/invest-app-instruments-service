package me.robert.instruments

class InstrumentService(private val repository: InstrumentRepository) {
    fun search(
        query: String?,
        type: InstrumentType?,
        sort: InstrumentSort?,
        direction: SortDirection,
        limit: Int,
        offset: Int
    ): InstrumentListResponse {
        val result = repository.search(query, type, sort, direction, limit, offset)

        return InstrumentListResponse(
            items = result.items,
            total = result.total,
            limit = limit,
            offset = offset
        )
    }

    fun getById(id: String): Instrument? = repository.findById(id)
}
