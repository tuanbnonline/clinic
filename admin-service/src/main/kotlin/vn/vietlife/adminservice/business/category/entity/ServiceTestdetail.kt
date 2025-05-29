package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(
    name = "sys_service_testdetail",
)
class ServiceTestdetail(
    var serviceId: Long? = null,
    var parameterCode: String? = null,
    var unit: String? = null,
    var maleMinValue: Double? = null,
    var maleMaxValue: Double? = null,
    var femaleMinValue: Double? = null,
    var femaleMaxValue: Double? = null,
    var childMinValue: Double? = null,
    var childMaxValue: Double? = null,
) : ACategory(), ICategoryCanDelete {
}