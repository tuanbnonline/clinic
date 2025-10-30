package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request

import java.util.UUID

data class ServiceComboCustomerMemberRequestDTO(
    var id: UUID? = null,
    var serviceComboCustomerId : UUID? = null, //service_combo_customer.id
    var comboId: UUID? = null, //service_combo_customer.combo_id
    var customerId: UUID? = null, //patient.id
)
