package vn.vietlife.utils.validator

import jakarta.validation.Valid


data class TestValidator(
    @field:MyCustomConstraint(
        custom1 = "var 1",
        custom2 = "var 2",
        message = "Name \${validatedValue}   must be equal {custom1} or {custom2}",
    )
    val name: String?,

    @field:Valid
    val nest: NestValidator,
)


data class NestValidator(
    @field:MyCustomConstraint(
        custom1 = "nest 1",
        custom2 = "nest 2",
        message = "Nest name 1 \${validatedValue} must be equal {custom1} or {custom2}",
    )
    val nestName1: String?,

    @field:MyCustomConstraint(
        custom1 = "nest 1",
        custom2 = "nest 2",
        message = "Nest name 2 \${validatedValue} must be equal {custom1} or {custom2}",
    )
    val nestName2: String?
)
