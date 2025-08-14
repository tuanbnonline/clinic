package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.adminservice.business.category.dto.request.StorageUserData
import vn.vietlife.adminservice.constant.StorageRole
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(name = "sys_storage_user")
@ErrorCode("SU")
class StorageUser(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var storageId: UUID? = null,
    var userId: UUID? = null,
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