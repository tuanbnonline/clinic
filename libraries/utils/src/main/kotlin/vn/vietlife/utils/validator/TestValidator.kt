package vn.vietlife.utils.validator


data class TestValidator(
    @field:MyCustomConstraint(
        custom1 = "var 1",
        custom2 = "var 2",
        message = "Name \${validatedValue} must be equal {custom1} or {custom2}",
    )
    val name: String?,
)
