package vn.vietlife.outpatientservice.business.lis.cytology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/lis-test-result/cytology")
class CytologyServiceTestResultController(//XN TBH
    val cytologyServiceTestResultService: CytologyServiceTestResultService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long
    ): BaseResponse {
        return BaseResponse(cytologyServiceTestResultService.findDetailByRegisterOrderNumber(registerOrderNumber, serviceId))
    }

    @PostMapping("/{registerOrderNumber}/file")
    fun attachFile(
        @PathVariable registerOrderNumber: String, @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(cytologyServiceTestResultService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long,
        @RequestBody param: CytologyTestResultRequest
    ): BaseResponse {
        return BaseResponse(cytologyServiceTestResultService.save(registerOrderNumber, serviceId, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: Long
    ): BaseResponse {
        return BaseResponse(cytologyServiceTestResultService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ) {
       cytologyServiceTestResultService.deliveryResult(registerOrderNumber)
    }
}
