package vn.vietlife.adminservice.business.category.dto.response

import java.util.UUID

interface StorageProjection {
    fun getId(): UUID
    fun getCode(): String
    fun getName(): String
}