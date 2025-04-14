package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale
import java.io.Serializable
import java.time.Instant
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale}
 */
data class EmployeePartnerSaleDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var partnerId: Long? = null,
    var partnerName: String? = null,
    var employeeId: Long? = null,
    var employeeName: String? = null,
    var startDate: Instant? = null,
    var endDate: Instant? = null,
    var facilityId: Long? = null,
    var facilityName: String? = null,
    var status: EmployeePartnerSale.Status? = null
) : Serializable {
    constructor(c: EmployeePartnerSale, partnerName: String?, employeeName: String?, facilityName: String?) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdateAt = c.lastUpdateAt,
        lastUpdateBy = c.lastUpdateBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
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