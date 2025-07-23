package vn.vietlife.outpatientservice.business.cls.labtest

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.cls.dto.SpecimenReceptionRequest
import vn.vietlife.outpatientservice.business.cls.dto.TestParameterRequest
import vn.vietlife.outpatientservice.business.cls.dto.TestResultRequest
import vn.vietlife.outpatientservice.business.cls.dto.TestResultSearch
import vn.vietlife.outpatientservice.business.cls.dto.WaitingTestSearch
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab")
class WaitingTestController(
    private val labTestService: LabTestService
) {
    @GetMapping("/waiting-test/search")
    fun searchWaitingTest(
        searchModel: WaitingTestSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestService.waitingTestSearch(searchModel, pageable))
    }

    @GetMapping("/specimen-reception/{sid}")
    fun findSpecimenReceptionBySid(
        @PathVariable sid: String
    ): BaseResponse {
        return BaseResponse(labTestService.findSpecimenReceptionBySid(sid))
    }

    @GetMapping("/specimen-reception")
    fun findAllPrescribedServiceReception(
        @RequestParam registerCode: String, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestService.findAllPrescribedServiceReception(registerCode, pageable))
    }

    @PutMapping("/specimen-reception/{sid}")
    fun collectSpecimen(
        @PathVariable sid: String, @RequestBody param: SpecimenReceptionRequest
    ): BaseResponse {
        return BaseResponse(labTestService.collectSpecimen(sid, param))
    }

    @GetMapping("/test-result/search")
    fun searchTestResult(
        searchModel: TestResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(labTestService.searchTestResult(searchModel, pageable))
    }

    //testType -> lis -> KQXN,gyn-> XN KHAC PHUKHOA,
    @GetMapping("/{testType}/test-result/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable testType: String,
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(labTestService.findTestResultDetailByRegisterOrderNumber(testType, registerOrderNumber))
    }

    //Luu tam
    @PutMapping("/{testType}/test-result/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable testType: String,
        @PathVariable registerOrderNumber: String,
        @RequestBody param: TestResultRequest
    ): BaseResponse {
        return BaseResponse(labTestService.saveTestResult(testType,registerOrderNumber, param))
    }

    @PostMapping("/{testType}/test-result/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable testType: String,
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(labTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Xac nhan ket qua
    @PutMapping("/{testType}/test-result/{registerOrderNumber}/confirm")
    fun confirmResult(
        @PathVariable testType: String,
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(labTestService.confirmResult(testType,registerOrderNumber))
    }

    //tra ket qua
    @PutMapping("/{testType}/test-result/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable testType: String,
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(labTestService.deliveryResult(testType,registerOrderNumber))
    }

    //Confirm  & unConfirm & Cancel chi tieu xet ngiem
    @PutMapping("/test-parameter")
    fun updateTestParameter(
        @RequestBody param: TestParameterRequest
    ): BaseResponse {
        return BaseResponse(labTestService.updateTestParameter(param))
    }

}
