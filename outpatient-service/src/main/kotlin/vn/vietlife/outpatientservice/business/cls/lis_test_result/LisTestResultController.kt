package vn.vietlife.outpatientservice.business.cls.lis_test_result

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.cls.SpecimenService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lis-test-result")
class LisTestResultController(
    private val lisTestResultService: LisTestResultService,
    private val specimenService: SpecimenService
) {
    @GetMapping("/waiting-test/search")
    fun searchWaitingTest(
        searchModel: WaitingTestSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(specimenService.waitingTestSearch(searchModel, pageable))
    }

    @GetMapping("/other-result/search")
    fun searchOtherResult(
        searchModel: OtherTestResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.searchOtherResult(searchModel, pageable))
    }

    @GetMapping("/specimen-reception/{sid}")
    fun findSpecimenReceptionBySid(
        @PathVariable sid: String
    ): BaseResponse {
        return BaseResponse(specimenService.findSpecimenReceptionBySid(sid))
    }

    @GetMapping("/specimen-reception")
    fun findAllPrescribedServiceReception(
        @RequestParam registerCode: String, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(lisTestResultService.findAllPrescribedServiceReception(registerCode, pageable))
    }

    @PutMapping("/specimen-reception/{sid}")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody param: SpecimenReceptionRequest
    ): BaseResponse {
        return BaseResponse(lisTestResultService.collectSpecimen(sid, param))
    }

}
