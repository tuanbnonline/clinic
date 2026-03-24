package vn.vietlife.paraclinicalservice.lab.other

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse

//@Permission(Action.VIEW)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}")
class OtherTestResultController(
    private val otherTestResultRepository: OtherTestResultRepository,
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    //XN KHAC XNTBH,XNGPB, XNVS.KSD,XNVS.STN,XNVS.NCDD
    @GetMapping("/other-result/search")
    fun searchOtherResult(
        searchModel: OtherTestResultSearch, pageable: Pageable
    ): Any {
        if (searchModel.serviceGroupCodes!!.isEmpty())
            searchModel.serviceGroupCodes!!.addAll(
                listOf(
                    ServiceGroupCode.XNDT.code,
                    ServiceGroupCode.XNTT.code,
                    ServiceGroupCode.XNVS.code,
                    ServiceGroupCode.XNTBH.code,
                    ServiceGroupCode.XNGPB.code,
                    ServiceGroupCode.XNK.code
                )
            )
        return BaseResponse(
            otherTestResultRepository.searchOtherServiceResult(
                searchModel, false,
                pageable
            )
        )
    }
}
