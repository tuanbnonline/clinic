package vn.vietlife.paymentservice.integration.mb.dto.response

data class MBPagination(
    val page: Int,
    val size: Int,
    val totalRecord: Int,
    val totalPage: Int,
)
