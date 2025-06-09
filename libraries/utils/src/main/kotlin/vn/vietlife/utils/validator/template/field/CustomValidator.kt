package vn.vietlife.utils.validator.template.field

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class CustomValidator : ConstraintValidator<MyCustomConstraint, String?> {
    private lateinit var custom1: String;
    private lateinit var custom2: String;

    override fun isValid(fieldValue: String?, ctx: ConstraintValidatorContext): Boolean {
        return custom1 == fieldValue || custom2 == fieldValue
    }

    override fun initialize(constraintAnnotation: MyCustomConstraint) {
        custom1 = constraintAnnotation.custom1
        custom2 = constraintAnnotation.custom2
        super.initialize(constraintAnnotation)
    }
}