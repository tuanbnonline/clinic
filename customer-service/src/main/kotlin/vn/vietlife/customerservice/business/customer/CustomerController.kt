package vn.vietlife.customerservice.business.customer

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/customer")
class CustomerController {
    @PostMapping("/account")
    fun createCustomerAccount() {

    }
}