package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.customerservice.business.service_customer_combo.entity.ServiceComboCustomerDetail}
 */
data class ServiceCustomerComboDetailDTO(
    var id: UUID? = null,
    var serviceComboCustomerId: UUID? = null,
//    var comboId: UUID? = null,
//    var customerId: UUID? = null,
    var serviceId: UUID? = null,
    var quantity: Int? = null,
    var quantityUsed: Int? = null,
    var quantityLeft: Int? = null
) : Serializable