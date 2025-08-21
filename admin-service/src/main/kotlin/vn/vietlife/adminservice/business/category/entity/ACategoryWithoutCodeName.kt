package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@MappedSuperclass
abstract class ACategoryWithoutCodeName(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    override var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
) : BaseEntity(), ICategoryCanDelete {
}