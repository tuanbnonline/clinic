package vn.vietlife.customerservice.business.pricePolicy.dto.response

interface PricePolicyDetailProjection {
    fun getId(): Long?
    fun getPricePolicyId(): Long?
    fun getServiceGroupId(): Long?
    fun getServiceGroupName(): String?
    fun getServiceId(): Long?
    fun getServiceName(): String?
    fun getValue(): Double?
}