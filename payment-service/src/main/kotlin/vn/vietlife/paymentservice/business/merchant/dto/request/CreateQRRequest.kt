package vn.vietlife.paymentservice.business.merchant.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.databind.JsonNode
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime
import java.util.*

data class CreateQRRequest(
    var clientMessageId: UUID = UUID.randomUUID(),
    var feeId: UUID? = null,
    var psdId: UUID? = null,
    @field:NotNull
    var transactionAmount: Number? = null,
    //MB
    var terminalId: String? = null,
    var isUpdate: Boolean = false,
    @JsonIgnore
    var referenceLabelTime: LocalDateTime? = null,
    var referenceLabelCode: String? = null,

    var data: JsonNode? = null,
)
