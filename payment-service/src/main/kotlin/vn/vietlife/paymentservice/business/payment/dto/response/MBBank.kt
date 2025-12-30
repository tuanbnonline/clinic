package vn.vietlife.paymentservice.business.payment.dto.response


/**
 * 00 | String | Success | Giao dịch thành công
 * 02 | String | Invalid order | Giao dịch không hợp lệ
 * 07 | String | Merchant is not exist | Merchant không tồn tại.
 * 12 | String | False checksum | Checksum không chính xác.
 * 99 | String | Internal error | Lỗi hệ thống
 *
 *
 * - Nếu merchant phản hồi các mã lỗi 02, 07, 12 thì MB sẽ thực hiện hoàn tiền giao dịch.
 * - Trong trường hợp Merchant trả mã lỗi khác với những mã lỗi quy định trong tài
 * liệu tích hợp thì sẽ không revert mà giữ lại tiền chờ đối soát.
 * */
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