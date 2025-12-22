package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_facility")
class Facility(
    var vnCode: String? = null,
    var vnInsCode: String? = null,
    var specialityFacilityId: UUID? = null,
    var typeFacilityId: UUID? = null,
    var groupFacilityId: UUID? = null,
    var areaId: UUID? = null,
    var provinceId: UUID? = null,
    var fullAddress: String? = null,
) : ACategory(), ICategoryCanDelete