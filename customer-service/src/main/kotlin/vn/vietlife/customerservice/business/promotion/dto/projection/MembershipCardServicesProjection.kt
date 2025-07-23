package vn.vietlife.customerservice.business.promotion.dto.projection

interface MembershipCardServicesProjection {
    fun getId(): Long?
    fun getMembershipId(): Long?
    fun getServiceId(): Long?
    fun getServiceCode(): String?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
}