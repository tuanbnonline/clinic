package vn.vietlife.utils.validator

import jakarta.validation.Validator
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.validator.commons.validateAndThrow

@RestController
@RequestMapping("validator")
class TestValidatorController(
) {
    @Autowired
    lateinit var validator: Validator

    @PostMapping
    fun testValidate(@Validated @RequestBody input: TestValidator): Boolean {
        return true
    }

    @PostMapping("/phone")
    fun testValidate2(@Validated @RequestBody input: PhoneNumberTest): Boolean {
        return true
    }

    @PostMapping("/plain")
    fun testValidateService(@RequestBody input: TestValidator): Boolean {
        validator.validateAndThrow(input);
        return true
    }

    @GetMapping
    fun testRequestValidator(@Validated input: TestValidator): Boolean {
        return true
    }
}