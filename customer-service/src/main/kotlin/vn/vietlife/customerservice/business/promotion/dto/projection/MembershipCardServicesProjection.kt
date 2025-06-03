package vn.vietlife.customerservice.business.promotion.dto.projection

interface MembershipCardServicesProjection {
    fun getId(): Long?
    fun getMemcardCode(): String?
    fun getServiceId(): Long?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
}