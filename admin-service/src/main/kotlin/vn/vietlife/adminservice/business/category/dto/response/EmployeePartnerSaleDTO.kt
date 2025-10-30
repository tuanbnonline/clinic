package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import vn.vietlife.core.constant.admin.EmployeePartnerSaleStatus
import java.io.Serializable
import java.time.LocalDate
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale}
 */
data class EmployeePartnerSaleDTO(
    var id: UUID? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var partnerId: UUID? = null,
    var partnerName: String? = null,
    var employeeId: UUID? = null,
    var employeeName: String? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var facilityId: UUID? = null,
    var facilityName: String? = null,
    var status: EmployeePartnerSaleStatus? = null
) : Serializable {
    constructor(c: EmployeePartnerSale, partnerName: String?, employeeName: String?, facilityName: String?) : this(
        id = c.id,
        isActive = c.isActive,
        partnerId = c.partnerId,
        partnerName = partnerName,
        employeeId = c.employeeId,
        employeeName = employeeName,
        startDate = c.startDate,
        endDate = c.endDate,
        facilityId = c.facilityId,
        facilityName = facilityName,
        status = c.status,
    )
}