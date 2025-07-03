package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.business.category.dto.request.StorageUserData
import vn.vietlife.adminservice.constant.StorageRole
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode

@Entity
@Table(name = "sys_storage_user")
@ErrorCode("SU")
class StorageUser(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var storageId: Long? = null,
    var userId: Long? = null,
    var storageRole: StorageRole? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {

    constructor(storageUserData: StorageUserData, storageId: Long) : this(
        storageId = storageId,
        userId = storageUserData.userId,
        storageRole = storageUserData.storageRole,
    )
}