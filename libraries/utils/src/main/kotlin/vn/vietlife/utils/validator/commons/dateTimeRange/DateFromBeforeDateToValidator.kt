package vn.vietlife.utils.validator.commons.dateTimeRange

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext

class DateFromBeforeDateToValidator : ConstraintValidator<DateFromBeforeDateToConstraint, IDateFromDateToConstraint?> {
    override fun isValid(p0: IDateFromDateToConstraint?, p1: ConstraintValidatorContext?): Boolean {
        if (p0 == null || !p0.isCreate) return true
        if (p0.dateFrom == null || p0.dateTo == null) return true
        if (!p0.dateFrom!!.isAfter(p0.dateTo)) return true
        return false
    }
}