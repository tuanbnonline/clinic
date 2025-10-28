package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.TypeDataEnumType
import vn.vietlife.core.constant.admin.TypeData
import java.util.*

@Entity
@Table(
    name = "sys_service_ref_range",
)
class ServiceRefRange(
    var serviceId: UUID? = null,
    var parameterId: UUID? = null,
    @Type(TypeDataEnumType::class)
    @Column(columnDefinition = "hms.type_data")
    var typeData: TypeData? = null,
    var splitData: Boolean? = null,
    var generateValue: String? = null,
    var generateValueMin: Double? = null,
    var generateValueMax: Double? = null,

    var maleMinValue: Double? = null,
    var maleMaxValue: Double? = null,
    var femaleMinValue: Double? = null,
    var femaleMaxValue: Double? = null,
    var childMinValue: Double? = null,
    var childMaxValue: Double? = null,
) : ACategory(), ICategoryCanDelete

