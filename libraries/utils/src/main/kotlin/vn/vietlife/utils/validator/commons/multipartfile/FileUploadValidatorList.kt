package vn.vietlife.utils.validator.commons.multipartfile

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile

@Component
class FileUploadValidatorList(
    private val props: FileUploadProperties,
) : ConstraintValidator<FileUploadConstraintList, Collection<MultipartFile>?> {
    private var annAllowedTypes: List<String> = emptyList()
    private var annMaxSize: Long = -1

    override fun isValid(files: Collection<MultipartFile>?, ctx: ConstraintValidatorContext): Boolean {
        if (files == null) return true

        // 🔥 Nếu annotation không khai báo -> dùng config trong application.yml
        val allowedTypes =
            annAllowedTypes.ifEmpty { props.allowedTypes }

        val maxSize =
            if (annMaxSize > 0) annMaxSize else props.maxSize

        // maxFiles validator nằm trong service (list)
        // validator này chỉ chạy cho từng file

        files.forEach { file ->
            // MIME check
            if (!allowedTypes.contains(file.contentType)) {
                return false
            }

            // Size check
            if (file.size > maxSize) {
                return false
            }
        }


        return true
    }

    override fun initialize(ann: FileUploadConstraintList) {
        annAllowedTypes = ann.allowedTypes.map { it.type }
        annMaxSize = ann.maxSize
    }
}