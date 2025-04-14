package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_active_ingredient")
class ActiveIngredient(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var medicineId: Long? = null,
    var activeIngredient: Long? = null,
) : ICategory