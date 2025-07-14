package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.adminservice.business.category.entity.StorageUser
import vn.vietlife.adminservice.constant.StorageRole

data class StorageUserResponse(
    var id: Long? = null,
    var storageId: Long? = null,
    var storageName: String? = null,
    var userId: Long? = null,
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
    fun getId(): Long?
    fun getStorageId(): Long?
    fun getStorageName(): String?
    fun getUserId(): Long?
    fun getUserName(): String?
    fun getEmployeeId(): Long?
    fun getEmployeeName(): String?
    fun getStorageRole(): Short?
}


