package vn.vietlife.utils.validator.template.`class`

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import vn.vietlife.utils.validator.TestValidator
import vn.vietlife.utils.validator.commons.dateTimeRange.DateFromBeforeDateToConstraint

class MyCustomClassValidator : ConstraintValidator<DateFromBeforeDateToConstraint, TestValidator?> {
    override fun isValid(p0: TestValidator?, p1: ConstraintValidatorContext?): Boolean {
        if (p0?.dateFrom == null || p0.dateTo == null) return true
        if (!p0.dateFrom.isAfter(p0.dateTo)) return true
        return false
    }

}