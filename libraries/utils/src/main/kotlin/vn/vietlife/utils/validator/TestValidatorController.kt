package vn.vietlife.utils.validator

import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("validator")
class TestValidatorController {

    @PostMapping
    fun testValidate(@Validated @RequestBody input: TestValidator): Boolean {
        return true;
    }
}