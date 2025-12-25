package vn.vietlife.paymentservice.business.payment.dto.response


data class MerchantOrderUpdateResponse(
    val resCode: String?,
    val resDesc: String?
) {
}

data class QrCodeResponse(
    val clientMessageId: String?,
    val error: String?,
    val soaErrorCode: String?,
    val soaErrorDesc: String?,
    val data: String?,
    val qrcode: String?,
    val accountQR: String?
) {
}