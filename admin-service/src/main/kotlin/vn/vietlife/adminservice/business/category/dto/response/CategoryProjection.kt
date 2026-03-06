package vn.vietlife.adminservice.business.category.dto.response

import java.util.*

interface CategoryProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getOrderNum(): Int?
    fun getGroupId(): UUID?
    fun getGroupCode(): String?
    fun getGroupName(): String?
    fun getIsDefault(): Boolean?
    fun getParentId(): UUID?
    fun getParentName(): String?
}