package vn.vietlife.paymentservice.business.payment.dto.request.fee

import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO

data class FeeRequest(
    val feeModel:  FeeModel?,
    val lstServiceModel:  List<RegisterServiceResponseDTO>?
) {
}