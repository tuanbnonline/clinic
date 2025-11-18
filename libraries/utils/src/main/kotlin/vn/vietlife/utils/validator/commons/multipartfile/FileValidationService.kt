package vn.vietlife.utils.validator.commons.multipartfile

import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile

@Service
class FileValidationService(
    private val props: FileUploadProperties,
) {
    fun validate(
        files: List<MultipartFile>,
        override: FileUploadProperties? = null,
    ) {
        val config = override ?: props

        if (files.size > config.maxFiles) {
            throw IllegalArgumentException("Tối đa ${config.maxFiles} file")
        }

        files.forEach { file ->
            if (file.size > config.maxSize) {
                throw IllegalArgumentException("File ${file.originalFilename} vượt quá dung lượng cho phép")
            }

            if (!config.allowedTypes.contains(file.contentType)) {
                throw IllegalArgumentException("File ${file.originalFilename} không đúng định dạng")
            }
        }
    }

    fun validate(
        file: MultipartFile,
        override: FileUploadProperties? = null,
    ) {
        val config = override ?: props
        if (file.size > config.maxSize) {
            throw IllegalArgumentException("File ${file.originalFilename} vượt quá dung lượng cho phép")
        }

        if (!config.allowedTypes.contains(file.contentType)) {
            throw IllegalArgumentException("File ${file.originalFilename} không đúng định dạng")
        }
    }

}
