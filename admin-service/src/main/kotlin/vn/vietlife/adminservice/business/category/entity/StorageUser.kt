package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.adminservice.business.category.dto.request.StorageUserData
import vn.vietlife.core.config.enum.StorageRoleEnumType
import vn.vietlife.core.constant.admin.StorageRole
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@ResourceDef(code = "STORAGE_USER", name = "Người dùng kho")
@Entity
@Table(schema = "system", name = "sys_storage_user")
@ErrorCode("SU")
class StorageUser(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var userId: UUID? = null,
    @Type(StorageRoleEnumType::class)
    @Column(columnDefinition = "system.storage_role")
    var storageRole: StorageRole? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {

    constructor(storageUserData: StorageUserData, storageId: UUID) : this(
        storageId = storageId,
        userId = storageUserData.userId,
        storageRole = storageUserData.storageRole,
    )
}