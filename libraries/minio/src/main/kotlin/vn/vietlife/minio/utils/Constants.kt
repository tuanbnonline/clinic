package vn.vietlife.minio.utils

object Constants {
    const val PUBLIC_REQUEST_MAPPING_PREFIX: String = "/public/api"
    const val REQUEST_MAPPING_PREFIX: String = "/api"
    const val VERSION_API_V1: String = "/v1"
    const val GET_CONTENT_LINK_URL: String = "$REQUEST_MAPPING_PREFIX$VERSION_API_V1/files/content"
    const val GET_CONTENT_LINK_URL_PUBLIC: String = "$PUBLIC_REQUEST_MAPPING_PREFIX$VERSION_API_V1/files/content"
}