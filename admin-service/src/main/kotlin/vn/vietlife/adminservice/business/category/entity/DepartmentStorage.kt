package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DepartmentStorageEnumType
import vn.vietlife.core.constant.DepartmentStorageType
import java.util.*

@Entity
@Table(name = "sys_department_storage")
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
    val isDefault: Boolean? = null
) {

}