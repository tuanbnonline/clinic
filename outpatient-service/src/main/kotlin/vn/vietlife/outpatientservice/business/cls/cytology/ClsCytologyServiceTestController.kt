package vn.vietlife.outpatientservice.business.cls.cytology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab")
class ClsCytologyServiceTestController(//XN TBH
    val clsCytologyServiceTestService: ClsCytologyServiceTestService
) {

    @GetMapping("/cytology-test-result/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(clsCytologyServiceTestService.findDetailByRegisterOrderNumber(registerOrderNumber))
    }

    @PostMapping("/cytology-test-result/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(clsCytologyServiceTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/cytology-test-result/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestBody param: ClsCytologyTestResultRequest
    ): BaseResponse {
        return BaseResponse(clsCytologyServiceTestService.save(registerOrderNumber, param))
    }

    //Xac nhan ket qua
    @PutMapping("/cytology-test-result/{registerOrderNumber}/confirm")
    fun confirmResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsCytologyServiceTestService.confirmResult(registerOrderNumber))
    }

    //tra ket qua
    @PutMapping("/cytology-test-result/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsCytologyServiceTestService.deliveryResult(registerOrderNumber))
    }
}
