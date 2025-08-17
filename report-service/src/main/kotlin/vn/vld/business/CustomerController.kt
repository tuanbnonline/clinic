package vn.vld.business

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/report/customer")
class CustomerController(val customerService: CustomerService) {

    @GetMapping ("/cfg")
    fun getCfg(): Map<String, Any?> {
        customerService.getCfg()
    }
    @PostMapping
    fun findAll(@RequestBody dynamicQuery: DynamicQuery, pageable: Pageable): Any {
        return customerService.findAll(dynamicQuery, pageable)
    }

    @PostMapping("/excel")
    fun exportExcel(@RequestBody dynamicQuery: DynamicQuery?, response: HttpServletResponse) {
        customerService.exportExcel(null, response)
    }
}