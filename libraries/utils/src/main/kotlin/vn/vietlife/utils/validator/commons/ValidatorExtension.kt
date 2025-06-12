package vn.vietlife.utils.validator.commons

import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator

@Throws(org.hibernate.exception.ConstraintViolationException::class)
fun <T> Validator.validateAndThrow(entity: T, vararg var2: Class<*>) {
    val violations = this.validate(entity, *var2)
    if (violations.isNotEmpty()) {
        throw ConstraintViolationException(violations)
    }
}