package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_facility")
class Facility(
    var vnCode: String? = null,
    var vnInsCode: String? = null,
    var specialityFacilityId: Long? = null,
    var typeFacilityId: Long? = null,
    var groupFacilityId: Long? = null,
    var areaId: Long? = null,
    var provinceId: Long? = null,
    var fullAddress: String? = null,
) : ACategory(), ICategoryCanDelete {
}