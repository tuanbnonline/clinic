package vn.vietlife.paymentservice.integration.mb.dto.request

import jakarta.validation.constraints.NotNull


data class MBCreateQRFeignRequest(
    var terminalID: String? = null,
    var qrcodeType: Number = 4,
    var partnerType: Number = 2,
    var initMethod: Number = 12,
    @field:NotNull
    var transactionAmount: Number? = null,
    var billNumber: String? = null,
    var additionalAddress: Number = 0,
    var additionalMobile: Number = 0,
    var additionalEmail: Number = 0,
    //Đây là thông tin ghi nhận thời
    //gian cho đơn hàng mua sản
    //phẩm .Bắt buộc khi QRcode loại 3,4 . có định dạng
    //yymmddhhmm
    var referenceLabelTime: String? = null,
    //Đây là thông tin ghi nhận cho
    //chi tiết đơn hàng mua sản phẩm
    //.Bắt buộc khi QRcode loại 3,4 .
    //Mã đơn hàng viết liền ko dấu,
    //gồm số và chữ cái ko dấu
    var referenceLabelCode: String? = null,
    var transactionPurpose: String? = null,
    //QR duration
    var activeDuration: Number = 2,
    var addInfo: List<AdditionalData>? = null,
    var customerName: String? = null,
    var customerID: String? = null,
    var addInfoExtend: String? = null,
    //Khi có nhu cầu update số tiền
    //hoặc nội dung của mã đơn hàng
    //cũ đã tạo mã QR động
    //(referenceLabelCode).
    //- 1: đánh dấu đấy là request
    //update thông tin đơn hàng
    //- 0 hoặc null: tạo đơn hàng
    //mới
    var isUpdate: Number? = 0,
)


