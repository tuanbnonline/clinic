package vn.vietlife.adminservice.business.auth.dto.response

import java.util.*

interface RoleProjection {
    fun getId(): UUID
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getOrderNum(): Int?

    fun getSiteId(): UUID?
    fun getSiteName(): String?
}