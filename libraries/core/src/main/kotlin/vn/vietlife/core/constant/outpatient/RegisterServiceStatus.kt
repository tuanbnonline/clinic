package vn.vietlife.core.constant.outpatient

enum class RegisterServiceStatus {
    CREATED,
    PENDING_PAYMENT,
    PENDING_EXECUTION,
    EXECUTING,
    PENDING_CONFIRMATION,
    PENDING_RESULT,
    RELEASE_RESULTS,
    CANCELLED,
    EXECUTED,
}