package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_medicine_icd")
class MedicineIcd(
    var medicineId: Long? = null,
    var icdGroup: Long? = null,
    var icd: Long? = null,
    var type: Type? = null,
) : ACategory(), ICategoryCanDelete {
    enum class Type {
        SUGGESTED_INTERACTION,
        CONTRAINDICATED_INTERACTION,
    }
}