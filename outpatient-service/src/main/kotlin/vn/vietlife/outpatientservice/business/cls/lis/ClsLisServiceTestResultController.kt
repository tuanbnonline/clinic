package vn.vietlife.outpatientservice.business.cls.lis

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
import vn.vietlife.outpatientservice.business.cls.dto.TestParameterRequest
import vn.vietlife.outpatientservice.business.cls.dto.TestResultRequest
import vn.vietlife.outpatientservice.business.cls.dto.TestResultSearch
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab-test-result/lis")
class ClsLisServiceTestResultController(private val clsLisServiceTestResultService: ClsLisServiceTestResultService) {
    @GetMapping("/search")
    fun searchTestResult(
        searchModel: TestResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.searchTestResult(searchModel, pageable))
    }


    @GetMapping("/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.findTestResultDetailByRegisterOrderNumber(registerOrderNumber))
    }


    @PostMapping("/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestBody param: TestResultRequest
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.saveTestResult(registerOrderNumber, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm")
    fun confirmResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.confirmResult(registerOrderNumber))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.deliveryResult(registerOrderNumber))
    }

    //Confirm  & unConfirm & Cancel chi tieu xet ngiem
    @PutMapping("/test-parameter")
    fun updateTestParameter(
        @RequestBody param: TestParameterRequest
    ): BaseResponse {
        return BaseResponse(clsLisServiceTestResultService.updateTestParameter(param))
    }
}
