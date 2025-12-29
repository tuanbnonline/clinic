package vn.vietlife.paymentservice.integration.mb.dto.response

import java.util.*

data class MBBaseResponse<T>(
    val clientMessageId: UUID,
    var errorCode: String,
    var errorDesc: MutableList<String>,
    var data: T?,
)
