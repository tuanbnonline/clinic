package vn.vietlife.paymentservice.integration.mb.dto.response

data class MBCreateQRResponse(
    val qrcode: String,
    val accountQR: String,
)
