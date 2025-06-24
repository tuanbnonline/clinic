package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection

import java.time.LocalDateTime

interface ServiceCustomerComboHistoryProjection {
    fun getId(): Long?
    fun getServiceComboCustomerId(): Long?
    fun getDate(): LocalDateTime?
    fun getRegisterId(): Long?
    fun getServiceId(): Long?
    fun getRegisterCode(): String?

}