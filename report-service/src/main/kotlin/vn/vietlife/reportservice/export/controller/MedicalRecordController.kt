package vn.vietlife.reportservice.export.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.PageRequest
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.reportservice.export.DynamicQuery
import vn.vietlife.reportservice.export.service.CustomerService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/report/medical-record")
class MedicalRecordController(val customerService: CustomerService) {

    @GetMapping("/config", produces = [MediaType.APPLICATION_JSON_VALUE])
    fun getConfig(): String {
        return customerService.getCfg("json/exportdata/medical-record.cfg.json")
    }

    @PostMapping
    fun findAll(@RequestBody dynamicQuery: DynamicQuery) =
        BaseResponse(customerService.findAll(dynamicQuery, PageRequest
            .of(dynamicQuery.page, dynamicQuery.size)))

    @PostMapping("/excel")
    fun exportExcel(@RequestBody dynamicQuery: DynamicQuery, response: HttpServletResponse) {
        customerService.exportExcel(dynamicQuery, response)
    }
}