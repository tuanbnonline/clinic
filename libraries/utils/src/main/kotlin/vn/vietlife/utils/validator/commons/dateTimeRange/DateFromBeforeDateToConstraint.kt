package vn.vietlife.utils.validator.commons.dateTimeRange

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@MustBeDocumented
@Constraint(validatedBy = [DateFromBeforeDateToValidator::class])
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DateFromBeforeDateToConstraint(
    val message: String = "Ngày bắt đầu không được bé hơn ngày kết thúc",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)
