package vn.vietlife.paymentservice.business.payment.dto.request.discount

import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.RegisterServiceRequestDTO

data class DiscountRequest(
    val discountDTO: FeeDiscountRequestDTO?,
    val lstServiceDTO: List<RegisterServiceRequestDTO>?
) {
}