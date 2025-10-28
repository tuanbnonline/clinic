package vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection

import java.math.BigDecimal
import java.util.*

interface ServiceCustomerComboDetailProjection {
    fun getId(): UUID?
    fun getServiceComboCustomerId(): UUID?

    fun getServiceId(): UUID?
    fun getQuantity(): Int?
    fun getQuantityUsed(): Int?
    fun getQuantityLeft(): Int?
    fun getServiceName(): String?
    fun getServiceGroupName(): String?
    fun getPriceCombo(): BigDecimal?
}