package vn.vietlife.outpatientservice.business.lis.screen

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.sercurity.Permission
import vn.vietlife.core.sercurity.Source
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.business.lis.specimen.SpecimenService
import vn.vietlife.outpatientservice.business.lis.screen.dto.CompleteServiceSearch
import vn.vietlife.outpatientservice.business.lis.screen.dto.OtherTestResultSearch
import vn.vietlife.outpatientservice.business.lis.screen.dto.TestResultHistorySearch
import vn.vietlife.outpatientservice.business.lis.screen.pending_specimen_collection.PendingSpecimenCollectionSearch
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}")
@Permission(source = Source.CACHE)
class LisTestResultController(
    private val lisTestResultService: LisTestResultService,
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }


    //Lich Su Xet Nghiem
    @GetMapping("/history/search")
    fun searchTestHistory(
        searchModel: TestResultHistorySearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.searchTestHistory(searchModel, pageable))
    }

    //Hoan thanh Xet nghiem
    @GetMapping("/complete-service/search")
    fun searchCompleteService(
        searchModel: CompleteServiceSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.searchCompleteService(searchModel, pageable))
    }

    //XN KHAC XNTBH,XNGPB, XNVS.KSD,XNVS.STN,XNVS.NCDD
    @GetMapping("/other-result/search")
    fun searchOtherResult(
        searchModel: OtherTestResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.searchOtherResult(searchModel, pageable))
    }


}
