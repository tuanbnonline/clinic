package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_medicine_type")
class MedicineType(
    var medicineTypeId: Long? = null,
) : ACategory(), ICategoryCanDelete {
}