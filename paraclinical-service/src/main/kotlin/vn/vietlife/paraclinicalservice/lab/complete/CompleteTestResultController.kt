package vn.vietlife.paraclinicalservice.lab.complete

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse

//@Permission(Action.VIEW)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}")
class CompleteTestResultController(
    private val completeTestResultRepository: CompleteTestResultRepository,
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    //Hoan thanh Xet nghiem
    @GetMapping("/complete-service/search")
    fun searchCompleteService(
        searchModel: CompleteServiceSearch, pageable: Pageable
    ) = BaseResponse(
        completeTestResultRepository.searchCompleteService(
            searchModel,
            ClsServiceResultHeaderStatus.COMPLETE.name,
            ServiceType.XN.code,
            pageable
        )
    )
}
