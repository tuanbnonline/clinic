package vn.vietlife.paymentservice.business.merchant.dto.response

class CreateQRResponse(
    var qrCode: String,
    var accountQR: String? = null,
    //Theo đơn vị s
    var activeDuration: Int? = null,
    var referenceLabelCode: String
)
