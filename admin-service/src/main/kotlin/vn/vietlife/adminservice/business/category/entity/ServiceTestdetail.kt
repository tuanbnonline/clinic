package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(
    name = "sys_service_testdetail",
)
class ServiceTestdetail(
    var serviceId: Long? = null,
    var parameterId: Long? = null,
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
) : ACategory(), ICategoryCanDelete {
}

enum class TypeData {
    //Số
    S,

    //Ký tự
    T,

    //Có/Không
    B,

    //Âm tính/ dương tính
    N
}