package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.dto.projection.PromotionUsageLogSearchProjection

fun PromotionUsageLogSearchProjection.toDto(): PromotionUsageLogSearchResponseDTO {
    return PromotionUsageLogSearchResponseDTO(
        promotionUsageLogId = getPromotionUsageLogId(),
        customerCode = getCustomerCode(),
        customerFullName = getCustomerFullName(),
        customerBirthDate = getCustomerBirthDate(),
        customerAddress = getCustomerAddress(),
        customerPhone = getCustomerPhone(),
        registerCode = getRegisterCode(),
        usageDate = getUsageDate(),
        receiveNumber = getReceiveNumber(),
        usageValue = getUsageValue(),
        discountValue = getDiscountValue(),
        realReceiveValue = getRealReceiveValue(),
        voucherCode = getVoucherCode(),
        customerCardCode = getCustomerCardCode()
    )
}