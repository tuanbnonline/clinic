package vn.vietlife.utils.aspect

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Aspect
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraint
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraintList
import vn.vietlife.utils.validator.commons.multipartfile.FileValidationService
import kotlin.reflect.full.declaredMemberProperties

@Aspect
@Component
class FileValidationAspect(
    private val fileValidationService: FileValidationService,
) {

    //    @Around("within(@org.springframework.web.bind.annotation.RestController *)")
    fun validateFiles(joinPoint: ProceedingJoinPoint): Any {

        joinPoint.args.forEach { arg ->
            validateArg(arg)
        }

        return joinPoint.proceed()
    }

    private fun validateArg(arg: Any?) {
        if (arg == null) return

        val clazz = arg::class

        clazz.declaredMemberProperties.forEach { member ->
            val annotations = member.annotations

            val hasAnnotation = annotations.any {
                it.annotationClass in listOf(FileUploadConstraintList::class, FileUploadConstraint::class)
            }

            val value = member.getter.call(arg)

            // Nếu không có annotation → dùng custom check
            if (!hasAnnotation) {
                when (value) {
                    is MultipartFile -> {
                        // single file
                        fileValidationService.validate(value)
                    }

                    is List<*> -> {
                        // list of files
                        val files = value.filterIsInstance<MultipartFile>()
                        if (files.isNotEmpty()) {
                            fileValidationService.validate(files)
                        }
                    }
                }
            }
        }

    }

}
