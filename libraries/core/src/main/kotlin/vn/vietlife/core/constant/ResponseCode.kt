package vn.vietlife.core.constant

enum class ResponseCode(
    val code: String,
) {
    ADMIN_NOT_FOUND("01404"),
    ADMIN_BAD_REQUEST("01400"),
    ADMIN_PRECONDITION_FAILED("01412"),
    ADMIN_INTERNAL_SERVER_ERROR("01500"),
}