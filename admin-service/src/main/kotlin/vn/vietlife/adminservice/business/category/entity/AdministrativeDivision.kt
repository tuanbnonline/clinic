package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_administrative_division")
class AdministrativeDivision(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var type: Type? = null,
    var code: String? = null,
    var name: String? = null,
    var parentId: Long? = null,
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