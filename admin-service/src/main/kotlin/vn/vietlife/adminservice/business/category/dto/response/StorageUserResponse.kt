package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.core.constant.admin.StorageRole
import java.util.*

data class StorageUserResponse(
    var id: UUID? = null,
    var storageId: UUID? = null,
    var storageName: String? = null,
    var userId: UUID? = null,
    var userName: String? = null,
    var storageRole: StorageRole? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) {
    constructor(su: StorageUser, s: Storage, u: Employee) : this(
        id = su.id,
        storageId = su.storageId,
        storageName = s.name,
        userId = su.userId,
        userName = u.fullName,
        storageRole = su.storageRole,
        isActive = su.isActive,
        isDeleted = su.isDeleted,
    )
}

interface StorageUserProjection {
    fun getId(): UUID?
    fun getStorageId(): UUID?
    fun getStorageName(): String?
    fun getUserId(): UUID?
    fun getUserName(): String?
    fun getEmployeeId(): UUID?
    fun getEmployeeName(): String?
    fun getStorageRole(): StorageRole?
}


