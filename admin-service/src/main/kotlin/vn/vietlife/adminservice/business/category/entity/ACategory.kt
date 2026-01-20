package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.MappedSuperclass
import jakarta.validation.constraints.NotNull
import org.hibernate.annotations.ColumnDefault
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@MappedSuperclass
abstract class ACategory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    @field:NotNull
    override var code: String? = null,
    open var name: String? = null,
    var description: String? = null,
    open var isActive: Boolean = true,
    override var isDeleted: Boolean? = false,
    @ColumnDefault(value = "0")
    open var orderNum: Int? = 0,
) : BaseEntity(), ICategoryCanDelete, ICategoryHasCode {
    constructor(category: ACategory) : this(
        id = category.id,
        code = category.code,
        name = category.name,
        description = category.description,
        isActive = category.isActive,
        isDeleted = category.isDeleted,
    )
}