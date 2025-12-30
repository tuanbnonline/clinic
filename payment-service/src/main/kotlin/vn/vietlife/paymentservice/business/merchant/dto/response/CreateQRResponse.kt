package vn.vietlife.paymentservice.business.merchant.dto.response

open class CreateQRResponse(
    val qrCode: String,
    val accountQR: String? = null,
)
