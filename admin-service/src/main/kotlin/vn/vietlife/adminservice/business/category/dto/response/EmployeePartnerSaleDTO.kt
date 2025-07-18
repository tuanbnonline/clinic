package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import java.io.Serializable
import java.time.LocalDate

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale}
 */
data class EmployeePartnerSaleDTO(
    var id: Long? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var partnerId: Long? = null,
    var partnerName: String? = null,
    var employeeId: Long? = null,
    var employeeName: String? = null,
    var startDate: LocalDate? = null,
    var endDate: LocalDate? = null,
    var facilityId: Long? = null,
    var facilityName: String? = null,
    var status: EmployeePartnerSale.Status? = null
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