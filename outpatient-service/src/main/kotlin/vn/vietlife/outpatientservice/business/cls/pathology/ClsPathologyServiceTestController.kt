package vn.vietlife.outpatientservice.business.cls.pathology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lab-test-result/pathology")
class ClsPathologyServiceTestController(//XN Giai Phau Benh
    val clsPathologyServiceTestService: ClsPathologyServiceTestService
) {

    @GetMapping("/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.findDetailByRegisterOrderNumber(registerOrderNumber))
    }


    @PostMapping("/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestBody param: ClsPathologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.save(registerOrderNumber, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm")
    fun confirmResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.confirmResult(registerOrderNumber))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(clsPathologyServiceTestService.deliveryResult(registerOrderNumber))
    }
}
