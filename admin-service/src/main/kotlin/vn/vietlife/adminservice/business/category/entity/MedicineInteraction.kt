package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import jakarta.validation.constraints.NotNull
import vn.vietlife.adminservice.validators.MedicineInteractionConstraint
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_medicine_interaction")
@MedicineInteractionConstraint
class MedicineInteraction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var index: Index? = null,
    var medicineId: UUID? = null,
    //Nhom icd hoac nhom thuoc
    @field:NotNull
    var groupId: UUID? = null,
    //id icd hoac id thuoc, neu icd=null => hieu la tat ca icd cua nhom deu co tuong tac
    var itemId: UUID? = null,
    var type: Type? = null,
    var description: String? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
    var orderNum: Int? = null,
) : BaseEntity(), ICategoryCanDelete, Cloneable {
    enum class Type {
        SUGGESTED_INTERACTION,
        CONTRAINDICATED_INTERACTION,
    }

    enum class Index {
        MEDICINE_INTERACTION,
        ICD_INTERACTION,
    }

    public override fun clone(): MedicineInteraction {
        return super.clone() as MedicineInteraction
    }

}