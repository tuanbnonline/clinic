package vn.vietlife.pharmaservice.business.constant

enum class StockForecastStatus {
    DRAFT,
    WAITING_APPROVE,
    APPROVED,
    REJECTED,
    DISTRIBUTED;

    companion object {
        fun fromOrdinal(ordinal: Int): StockForecastStatus =
            StockForecastStatus.entries[ordinal]
    }
}