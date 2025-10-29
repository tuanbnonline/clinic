package vn.vietlife.core.constant.outpatient

enum class RegisterServiceStatus {
    CREATED,
    PENDING_PAYMENT,
    PENDING_EXECUTION,
    CANCELLED,
    EXECUTED,
    EXECUTING,
    PENDING_CONFIRMATION,
    PENDING_RESULT
}