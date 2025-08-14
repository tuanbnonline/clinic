package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_administrative_division")
class AdministrativeDivision(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var type: Type? = null,
    var code: String? = null,
    var name: String? = null,
    var parentId: UUID? = null,
    var shortName: String? = null,
    var fullName: String? = null,
    var path: String? = null,
    var isActive: Boolean = false,
    var isDeleted: Boolean = false,
) : BaseEntity() {
    enum class Type {
        PROVINCE,
        DISTRICT,
        WARD,
    }
}