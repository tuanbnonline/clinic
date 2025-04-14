package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_medicine_icd")
class MedicineIcd(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var medicineId: Long? = null,
    var icdGroup: Long? = null,
    var icd: Long? = null,
    var type: Type? = null,
) : ACategory(), ICategoryCanDelete {
    enum class Type {

    }
}