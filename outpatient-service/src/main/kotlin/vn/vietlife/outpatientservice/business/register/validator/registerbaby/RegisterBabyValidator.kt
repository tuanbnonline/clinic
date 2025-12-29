package vn.vietlife.outpatientservice.business.register.validator.registerbaby

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class RegisterBabyValidator(
) : ConstraintValidator<RegisterBabyConstraint, RegisterRequest?> {
    override fun isValid(p0: RegisterRequest?, p1: ConstraintValidatorContext): Boolean {
        val dateOfBirth = p0?.administrativeInfo?.dateOfBirth!!
        val relation = p0.relativeInfo?.relation
        val month = ChronoUnit.MONTHS.between(dateOfBirth, LocalDate.now())
        return !(month <= 72 && relation == null)
    }

}