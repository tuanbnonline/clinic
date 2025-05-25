package vn.vietlife.utils.validator

import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator

@Throws(ConstraintViolationException::class)
fun <T> Validator.validateAndThrow(entity: T, vararg var2: Class<*>) {
    val violations = this.validate(entity, *var2)
    if (violations.isNotEmpty()) {
        throw ConstraintViolationException(violations)
    }
}