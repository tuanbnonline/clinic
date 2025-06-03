package vn.vietlife.customerservice.business.promotion.dto.projection

interface VoucherServicesProjection {
    fun getId(): Long?
    fun getVoucherCode(): String?
    fun getServiceId(): Long?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
}