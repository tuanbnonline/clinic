package vn.vietlife.customerservice.business.servicecustomercombo.dto.response

import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection.ServiceCustomerComboDetailProjection
import vn.vietlife.customerservice.business.servicecustomercombo.dto.response.projection.ServiceCustomerComboProjection

data class PatientServiceComboDetails(
    var id: String? = null,
    var serviceCombo: ServiceCustomerComboProjection? = null,
    var details: List<ServiceCustomerComboDetailProjection> = emptyList(),
)
