package vn.vietlife.minio.dto

data class ObjectFileDTO(
    var linkUrl: String? = null,
    var linkUrlPublic: String? = null,
    var filePath: String? = null,
    var fileName: String? = null,
    var fileSize: Long? = null,
) {
}