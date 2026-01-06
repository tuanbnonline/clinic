package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.AdministrativeDivisionTypeEnumType
import vn.vietlife.core.constant.admin.AdministrativeDivisionType
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "ADMINISTRATIVE_DIVISION", name = "Đơn vị hành chính")
@Entity
@Table(schema = "system", name = "sys_administrative_division")
class AdministrativeDivision(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    @Type(AdministrativeDivisionTypeEnumType::class)
    @Column(columnDefinition = "system.administrative_division_type")
    var type: AdministrativeDivisionType? = null,
    var code: String? = null,
    var name: String? = null,
    var parentId: UUID? = null,
    var shortName: String? = null,
    var fullName: String? = null,
    var path: String? = null,
    var isActive: Boolean = false,
    var isDeleted: Boolean = false,
) : BaseEntity() {

}