package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DepartmentStorageEnumType
import vn.vietlife.core.constant.DepartmentStorageType

@Entity
@Table(name = "sys_department_storage")
data class DepartmentStorage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var departmentId: Long? = null,
    val storageId: Long? = null,
    @Type(DepartmentStorageEnumType::class)
    @Column(columnDefinition = "department_storage_type")
    var type: DepartmentStorageType? = null,
    val isDefault: Boolean? = null
) {

}