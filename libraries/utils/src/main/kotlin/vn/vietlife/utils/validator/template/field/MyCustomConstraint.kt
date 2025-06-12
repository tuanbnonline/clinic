package vn.vietlife.utils.validator.template.field

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@MustBeDocumented
@Constraint(validatedBy = [CustomValidator::class])
@Target(AnnotationTarget.FIELD, AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class MyCustomConstraint(
    val message: String = "{custom.field.invalid}",
    val custom1: String = "",  // biến custom
    val custom2: String = "",  // biến custom
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)