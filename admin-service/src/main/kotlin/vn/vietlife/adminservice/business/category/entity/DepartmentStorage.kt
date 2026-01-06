package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DepartmentStorageEnumType
import vn.vietlife.core.constant.DepartmentStorageType
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "DEPARTMENT_STORAGE", name = "Kho phòng ban")
@Entity
@Table(schema = "system", name = "sys_department_storage")
data class DepartmentStorage(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var departmentId: UUID? = null,
    val storageId: UUID? = null,
    @Type(DepartmentStorageEnumType::class)
    @Column(columnDefinition = "system.department_storage_type")
    var type: DepartmentStorageType? = null,
    val isDefault: Boolean? = null,
)