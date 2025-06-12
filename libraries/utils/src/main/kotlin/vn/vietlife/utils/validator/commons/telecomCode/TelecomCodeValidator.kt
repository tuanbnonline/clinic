package vn.vietlife.utils.validator.commons.telecomCode

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import org.springframework.stereotype.Component
import java.util.regex.Pattern

@Component
class TelecomCodeValidator(
    private val telecomCodeService: TelecomCodeService
) : ConstraintValidator<TelecomCodeConstraint, String?> {

    override fun isValid(fieldValue: String?, ctx: ConstraintValidatorContext): Boolean {
        if (fieldValue == null) return true
        //TODO: save to redis
        val telecomCode = telecomCodeService.getAllTelecomCodes()
        val unionCode =
            telecomCode.joinToString("|", transform = { it.code!! })
        val regex =
            Pattern.compile("^(${unionCode})\\d{7}$")
        return regex.matcher(fieldValue).matches()
    }

    override fun initialize(constraintAnnotation: TelecomCodeConstraint) {
        super.initialize(constraintAnnotation)
    }
}