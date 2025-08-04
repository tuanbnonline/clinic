package vn.vietlife.outpatientservice.business.lis.lis_test_result

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.lis.LisSpecimenService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lis-test-result")
class LisTestResultController(
    private val lisTestResultService: LisTestResultService,
    private val lisSpecimenService: LisSpecimenService
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    //Gửi ngoài xét nghiệm
    @PostMapping
    fun sendOutTest(registerOrderNumber: String) {
        lisTestResultService.sendOutTest(registerOrderNumber)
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


    //Xet nghiem GUI NGOAI
    @GetMapping("/out-service/search")
    fun searchOutService(
        searchModel: OutServiceSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.searchOutService(searchModel, pageable))
    }

    // GUI XN NGOAI
    @PostMapping("/out-service/send")
    fun updateOutService(
        param: SendOutService
    ): BaseResponse {
        return BaseResponse(lisTestResultService.sendOutService(param))
    }

    //Nhan KQ XN GUI NGOAI
    @PostMapping("/out-service/reported")
    fun updateOutService(
        param: ReportedOutService
    ): BaseResponse {
        return BaseResponse(lisTestResultService.reportedOutService(param))
    }

    //Tra KQ Xet nghiem GUI NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/delivery")
    fun deliveryOutService(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(lisTestResultService.deliveryOutService(registerOrderNumber))
    }

    //Cho tiep nhan mau
    @GetMapping("/waiting-test/search")
    fun searchWaitingTest(
        searchModel: WaitingTestSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisSpecimenService.waitingTestSearch(searchModel, pageable))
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
        return BaseResponse(lisSpecimenService.findSpecimenReceptionBySid(sid))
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
