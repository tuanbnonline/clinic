package vn.vietlife.paymentservice.business.merchant.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.validation.constraints.NotNull
import java.util.*

data class RefundQRRequest(
    var clientMessageId: UUID = UUID.randomUUID(),
    @field:NotNull
    var transactionAmount: Number? = null,
    //MB
    var terminalId: String? = null,
    var isUpdate: Boolean = false,
    @JsonIgnore
    var referenceLabelCode: String

)
