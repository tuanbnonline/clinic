package vn.vietlife.utils.feign.dto.request

import vn.vietlife.core.constant.StorageType

data class FileUploadRequest(
    val objectId: Long,
    val objectType: String?,
    val storageType: StorageType = StorageType.LOCAL,
    val channel: String? = null
)
