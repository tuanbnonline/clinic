package vn.vietlife.core.constant.outpatient

enum class RegisterServiceStatus {
    CREATED,
    PENDING_PAYMENT,
    PENDING_EXECUTION,
    PENDING_CONFIRMATION,
    PENDING_RESULT,
    CANCELLED,
    EXECUTED,
    EXECUTING,
    RELEASE_RESULTS
}