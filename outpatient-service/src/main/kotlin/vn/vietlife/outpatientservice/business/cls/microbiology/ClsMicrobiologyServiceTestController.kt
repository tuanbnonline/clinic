package vn.vietlife.outpatientservice.business.cls.microbiology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab")
class ClsMicrobiologyServiceTestController(val clsMicrobiologyServiceTestService: ClsMicrobiologyServiceTestService) {

    //testType -> lis -> KQXN,gyn-> XN KHAC PHUKHOA,
    @GetMapping("/microbiology-test-result/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(clsMicrobiologyServiceTestService.findDetailByRegisterOrderNumber(registerOrderNumber))
    }


    @PostMapping("/microbiology-test-result/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(clsMicrobiologyServiceTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/microbiology-test-result/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestBody param: ClsMicrobiologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(clsMicrobiologyServiceTestService.save(registerOrderNumber, param))
    }

    //Xac nhan ket qua
    @PutMapping("/microbiology-test-result/{registerOrderNumber}/confirm")
    fun confirmResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsMicrobiologyServiceTestService.confirmResult(registerOrderNumber))
    }

    //tra ket qua
    @PutMapping("/microbiology-test-result/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsMicrobiologyServiceTestService.deliveryResult(registerOrderNumber))
    }
}
