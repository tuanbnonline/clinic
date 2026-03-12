package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class BusinessPartnerRequest(
    var groupPartner: UUID? = null,
    var facilityId: UUID? = null,
    var addressId: UUID? = null,
    var addressText: String? = null,
    var fullAddress: String? = null,
    var phoneNumber: String? = null,
    var employeeId: UUID? = null,
    var isCustomer: Boolean = false,
    var isSupplier: Boolean = false,
    var code: String? = null,
    var name: String? = null,
    var isActive: Boolean = true,
)