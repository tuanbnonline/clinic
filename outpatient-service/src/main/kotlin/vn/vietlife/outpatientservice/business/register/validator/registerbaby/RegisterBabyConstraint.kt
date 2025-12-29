package vn.vietlife.outpatientservice.business.register.validator.registerbaby

import jakarta.validation.Constraint
import jakarta.validation.Payload
import kotlin.reflect.KClass

@MustBeDocumented
@Constraint(validatedBy = [RegisterBabyValidator::class])
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RegisterBabyConstraint(
    val message: String = "Bệnh nhân nhỏ hơn 72 tháng tuổi phải có người giám hộ.",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = [],
)
