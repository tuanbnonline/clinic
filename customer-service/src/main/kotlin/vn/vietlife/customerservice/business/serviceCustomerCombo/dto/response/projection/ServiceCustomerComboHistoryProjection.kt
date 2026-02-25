package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response.projection

import java.time.LocalDateTime
import java.util.*

interface ServiceCustomerComboHistoryProjection {
    fun getId(): UUID?
    fun getServiceComboCustomerId(): UUID?
    fun getDate(): LocalDateTime?
    fun getRegisterId(): UUID?
    fun getServiceId(): UUID?
    fun getRegisterCode(): String?

}