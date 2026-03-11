package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.BusinessPartner
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Employee
import java.util.*

data class BusinessPartnerResponse(
    var groupPartner: UUID? = null,
    var facilityId: UUID? = null,
    var groupPartnerName: String? = null,
    var groupPartnerCode: String? = null,
    var addressId: UUID? = null,
    var addressText: String? = null,
    var fullAddress: String? = null,
    var phoneNumber: String? = null,
    var employeeId: UUID? = null,
    var employeeName: String? = null,
    var isCustomer: Boolean = false,
    var isSupplier: Boolean = false,
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var isActive: Boolean = true,
) {
    constructor(
        businessPartner: BusinessPartner,
        groupPartner: Category?,
        employee: Employee?,
    ) : this(
        facilityId = businessPartner.facilityId,
        groupPartner = businessPartner.groupPartner,
        groupPartnerName = groupPartner?.name,
        groupPartnerCode = groupPartner?.code,
        addressId = businessPartner.addressId,
        addressText = businessPartner.addressText,
        fullAddress = businessPartner.fullAddress,
        phoneNumber = businessPartner.phoneNumber,
        employeeId = businessPartner.employeeId,
        employeeName = employee?.fullName,
        isCustomer = businessPartner.isCustomer,
        isSupplier = businessPartner.isSupplier,
        id = businessPartner.id,
        code = businessPartner.code,
        name = businessPartner.name,
        isActive = businessPartner.isActive,
    ) {

    }
}