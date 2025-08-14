package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(name = "sys_med_active_ingredient")
class MedActiveIngredient(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var medicineId: UUID? = null,
    var activeIngredient: UUID? = null,
) : ICategory