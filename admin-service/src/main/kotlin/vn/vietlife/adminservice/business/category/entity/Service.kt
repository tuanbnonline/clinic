package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_service")
class Service(
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var codeVnInsPrice: String? = null,
    var shortName: String? = null,
    var vnInsName: String? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupCode: String? = null,
    var isLis: Boolean? = false,
    var isOutService: Boolean? = false,
    var speciality: Long? = null,
    var unit: Long? = null,
    var onTheSpot: Boolean? = null,
    var testParameter: Boolean? = false,
    var typeProcedureSurgery: Long? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null,
) : ACategory(), ICategoryCanDelete {
}
