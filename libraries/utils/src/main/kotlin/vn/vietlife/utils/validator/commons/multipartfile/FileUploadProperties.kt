package vn.vietlife.utils.validator.commons.multipartfile

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "file-upload")
data class FileUploadProperties(
    val allowedTypes: List<String> = emptyList(),
    val maxSize: Long = 0,
    val maxFiles: Int = 0,
)
