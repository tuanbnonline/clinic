package vn.vietlife.core.constant.pharma

enum class StockForecastStatus {
    DRAFT,
    CREATED,
    WAITING_APPROVE,
    WAITING_EXPORT,
    APPROVED,
    REJECTED,
    CANCELLED,
    WAITING_RECEIVE,
    RECEIVED_PARTIAL,
    COMPLETED;
}
