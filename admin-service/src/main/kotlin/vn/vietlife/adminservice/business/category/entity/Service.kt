package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_service")
class Service(
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var codeVnInsPrice: String? = null,
    var shortName: String? = null,
    var vnInsName: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupCode: String? = null,
    var isLis: Boolean? = false,
    var isOutService: Boolean? = false,
    var separatePrint: Boolean? = true,
    var speciality: UUID? = null,
    var unit: UUID? = null,
    var onTheSpot: Boolean? = null,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: UUID? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null,
    var separatePrint: Boolean? = true
) : ACategory(), ICategoryCanDelete {
}
