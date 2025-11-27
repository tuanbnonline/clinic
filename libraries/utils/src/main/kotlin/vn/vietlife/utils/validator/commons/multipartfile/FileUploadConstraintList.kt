package vn.vietlife.utils.validator.commons.multipartfile

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass


@MustBeDocumented
@Constraint(validatedBy = [FileUploadValidatorList::class])
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.VALUE_PARAMETER,
    AnnotationTarget.TYPE_PARAMETER,
    AnnotationTarget.TYPE
)
@Retention(AnnotationRetention.RUNTIME)
annotation class FileUploadConstraintList(
    val message: String = "Tệp không hợp lệ",
    val allowedTypes: Array<AllowedMimeType> = [],

    val maxSize: Long = -1,

    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)