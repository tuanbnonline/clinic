package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import jakarta.validation.constraints.NotNull
import org.hibernate.annotations.Type
import vn.vietlife.adminservice.validators.MedicineInteractionConstraint
import vn.vietlife.core.config.enum.MedicineInteractionIndexEnumType
import vn.vietlife.core.config.enum.MedicineInteractionTypeEnumType
import vn.vietlife.core.constant.admin.MedicineInteractionIndex
import vn.vietlife.core.constant.admin.MedicineInteractionType
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "MEDICINE_INTERACTION", name = "Tương tác thuốc")
@Entity
@Table(schema = "system", name = "sys_medicine_interaction")
@MedicineInteractionConstraint
class MedicineInteraction(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    @Type(MedicineInteractionIndexEnumType::class)
    @Column(columnDefinition = "system.medicine_interaction_index")
    var index: MedicineInteractionIndex? = null,
    var medicineId: UUID? = null,
    //Nhom icd hoac nhom thuoc
    @field:NotNull
    var groupId: UUID? = null,
    //id icd hoac id thuoc, neu icd=null => hieu la tat ca icd cua nhom deu co tuong tac
    var itemId: UUID? = null,
    @Type(MedicineInteractionTypeEnumType::class)
    @Column(columnDefinition = "system.medicine_interaction_type")
    var type: MedicineInteractionType? = null,
    var description: String? = null,
    override var isDeleted: Boolean? = false,
    var isActive: Boolean? = true,
    var orderNum: Int? = null,
) : BaseEntity(), ICategoryCanDelete, Cloneable {


    public override fun clone(): MedicineInteraction {
        return super.clone() as MedicineInteraction
    }

}