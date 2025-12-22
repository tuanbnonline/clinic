package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "system", name = "sys_med_active_ingredient")
class MedActiveIngredient(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var medicineId: UUID? = null,
    var activeIngredient: UUID? = null,
    var major: Boolean? = false,
) : ICategory