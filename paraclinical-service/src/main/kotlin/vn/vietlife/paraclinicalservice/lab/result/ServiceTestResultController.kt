package vn.vietlife.paraclinicalservice.lab.result

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/test-result")
class ServiceTestResultController(
    private val serviceTestResultService: ServiceTestResultService
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    @GetMapping("/search")
    fun searchTestResult(
        searchModel: ServiceTestResultSearch, pageable: Pageable
    ) = BaseResponse(serviceTestResultService.findServiceTestResults(searchModel, pageable))
}
