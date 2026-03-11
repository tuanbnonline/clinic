package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@ResourceDef(code = "BUSINESS_PARTNER", name = "Đối tác")
@Entity
@Table(schema = "system", name = "sys_business_partner")
@ErrorCode("PHA")
class BusinessPartner(
    var groupPartner: UUID? = null,
    var facilityId: UUID? = null,
    var addressId: UUID? = null,
    var addressText: String? = null,
    var fullAddress: String? = null,
    var phoneNumber: String? = null,
    var employeeId: UUID? = null,
    var isCustomer: Boolean = false,
    var isSupplier: Boolean = false,
) : ACategory() {
}