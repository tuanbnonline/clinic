package vn.vietlife.utils.validator

import jakarta.validation.Valid
import vn.vietlife.utils.validator.commons.dateTimeRange.DateFromBeforeDateToConstraint
import vn.vietlife.utils.validator.commons.telecomCode.TelecomCodeConstraint
import vn.vietlife.utils.validator.template.field.MyCustomConstraint
import java.time.LocalDate


@DateFromBeforeDateToConstraint
data class TestValidator(
    @field:MyCustomConstraint(
        custom1 = "var 1",
        custom2 = "var 2",
        message = "Name \${validatedValue}   must be equal {custom1} or {custom2}",
    )
    val name: String?,

    val name2: String?,

    @field:Valid
    val nest: NestValidator,

    val dateFrom: LocalDate?,
    val dateTo: LocalDate?,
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

data class PhoneNumberTest(
    @field:TelecomCodeConstraint
    val phone: String,
)