package vn.vietlife.outpatientservice.business.cls.lab_test_result

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.cls.dto.OtherResultSearch
import vn.vietlife.outpatientservice.business.cls.dto.SpecimenReceptionRequest
import vn.vietlife.outpatientservice.business.cls.dto.WaitingTestSearch
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab-test-result")
class LabTestResultController(
    private val labTestResultService: LabTestResultService
) {
    @GetMapping("/waiting-test/search")
    fun searchWaitingTest(
        searchModel: WaitingTestSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestResultService.waitingTestSearch(searchModel, pageable))
    }

    @GetMapping("/other-result/search")
    fun searchOtherResult(
        searchModel: OtherResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestResultService.searchOtherResult(searchModel, pageable))
    }

    @GetMapping("/specimen-reception/{sid}")
    fun findSpecimenReceptionBySid(
        @PathVariable sid: String
    ): BaseResponse {
        return BaseResponse(labTestResultService.findSpecimenReceptionBySid(sid))
    }

    @GetMapping("/specimen-reception")
    fun findAllPrescribedServiceReception(
        @RequestParam registerCode: String, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestResultService.findAllPrescribedServiceReception(registerCode, pageable))
    }

    @PutMapping("/specimen-reception/{sid}")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody param: SpecimenReceptionRequest
    ): BaseResponse {
        return BaseResponse(labTestResultService.collectSpecimen(sid, param))
    }

}
