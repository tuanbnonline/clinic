package vn.vietlife.utils.validator.commons.telecomCode

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@MustBeDocumented
@Constraint(validatedBy = [TelecomCodeValidator::class])
@Target(AnnotationTarget.FIELD, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class TelecomCodeConstraint(
    val message: String = "{custom.field.invalid}",

    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)

