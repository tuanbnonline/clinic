package vn.vietlife.utils.feign.dto.response

data class ObjectFileResponse(
    var linkUrl: String? = null,
    var linkUrlPublic: String? = null,
    var filePath: String? = null,
    var storagePath: String? = null,
    var fileName: String? = null,
    var fileSize: Long? = null,
)
