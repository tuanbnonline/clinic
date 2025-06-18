package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection

interface ServiceCustomerComboDetailProjection {
    fun getId(): Long?
    fun getServiceComboCustomerId(): Long?

    fun getServiceId(): Long?
    fun getQuantity(): Int?
    fun getQuantityUsed(): Int?
    fun getQuantityLeft(): Int?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?

}