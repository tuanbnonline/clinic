package vn.vietlife.paymentservice.business.merchant.dto.response

import java.time.LocalDateTime

class CreateQRResponse(
    var qrCode: String,
    var accountQR: String? = null,
    //Theo đơn vị s
    var activeDuration: Long? = null,
    var expireAt: LocalDateTime? = null,
    var referenceLabelCode: String,
)
