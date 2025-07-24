package vn.vietlife.outpatientservice.business.cls.pathology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab")
class ClsPathologyServiceTestController(val clsPathologyServiceTestService: ClsPathologyServiceTestService) {

    //testType -> lis -> KQXN,gyn-> XN KHAC PHUKHOA,
    @GetMapping("/pathology-test-result/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.findDetailByRegisterOrderNumber(registerOrderNumber))
    }


    @PostMapping("/pathology-test-result/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/pathology-test-result/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestBody param: ClsPathologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.save(registerOrderNumber, param))
    }

    //Xac nhan ket qua
    @PutMapping("/pathology-test-result/{registerOrderNumber}/confirm")
    fun confirmResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.confirmResult(registerOrderNumber))
    }

    //tra ket qua
    @PutMapping("/pathology-test-result/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.deliveryResult(registerOrderNumber))
    }
}
