package vn.vietlife.outpatientservice.business.lis.lis_test_result

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.CompleteServiceSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OtherTestResultSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.SpecimenReceptionRequest
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.TestResultHistorySearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.WaitingTestSearch
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/lis-test-result")
class LisTestResultController(
    private val lisTestResultService: LisTestResultService,
    private val specimenService: LabSpecimenService,
    private val requestUtils: RequestUtils
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    //Chuyen XN sang gui ngoai
    @PostMapping("/waiting-test/{registerOrderNumber}/move-send-out")
    fun moveRegisterOrderSendOut(
        @PathVariable registerOrderNumber: String
    ): Any {
        lisTestResultService.moveRegisterOrderSendOut(registerOrderNumber)
        return BaseResponse()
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

    //Cho tiep nhan mau
    @GetMapping("/waiting-test/search")
    fun searchWaitingTest(
        searchModel: WaitingTestSearch, pageable: Pageable
    ): BaseResponse {
        requestUtils.getUserId()
        return BaseResponse(specimenService.waitingTestSearch(searchModel, pageable))
    }

    //XN KHAC XNTBH,XNGPB, XNVS.KSD,XNVS.STN,XNVS.NCDD
    @GetMapping("/other-result/search")
    fun searchOtherResult(
        searchModel: OtherTestResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.searchOtherResult(searchModel, pageable))
    }

    //Chi tiet tiep nhan mau
    @GetMapping("/specimen-reception/{sid}")
    fun findSpecimenReceptionBySid(
        @PathVariable sid: String
    ): BaseResponse {
        return BaseResponse(specimenService.findSpecimenReceptionBySid(sid))
    }

    //Chi tiet tiep nhan mau
    @GetMapping("/specimen-reception/{sid}/barcode")
    fun findAllBarcodeBySid(
        @PathVariable sid: String
    ): BaseResponse {
        return BaseResponse(specimenService.findAllBarcodeBySid(sid))
    }

    @GetMapping("/specimen-reception")
    fun findAllPrescribedServiceReception(
        @RequestParam sid: String, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.findAllPrescribedServiceReception(sid, pageable))
    }

    @PutMapping("/specimen-reception/{sid}")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody param: SpecimenReceptionRequest
    ): BaseResponse {
        return BaseResponse(lisTestResultService.collectSpecimen(sid, param))
    }

}
