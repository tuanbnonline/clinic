package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.customerservice.business.service_customer_combo.entity.ServiceComboCustomerDetail}
 */
data class ServiceCustomerComboDetailDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var serviceComboCustomerId: Long? = null,
//    var comboId: Long? = null,
//    var customerId: Long? = null,
    var serviceId: Long? = null,
    var quantity: Int? = null,
    var quantityUsed: Int? = null,
    var quantityLeft: Int? = null
) : Serializable