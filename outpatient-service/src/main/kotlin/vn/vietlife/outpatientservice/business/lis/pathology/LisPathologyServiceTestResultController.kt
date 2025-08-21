package vn.vietlife.outpatientservice.business.lis.pathology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/lis-test-result/pathology")
class LisPathologyServiceTestResultController(//XN Giai Phau Benh
    val lisPathologyServiceTestResultService: LisPathologyServiceTestResultService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
    ): BaseResponse {
        return BaseResponse(
            lisPathologyServiceTestResultService.findDetailByRegisterOrderNumberAndServiceId(
                registerOrderNumber, serviceId
            )
        )
    }


    @PostMapping("/{registerOrderNumber}/file/{serviceId}")
    fun attachFile(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
        @RequestParam("file") fileAttach: MultipartFile
    ): BaseResponse {
        return BaseResponse(lisPathologyServiceTestResultService.attachFile(registerOrderNumber, fileAttach))
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
        @RequestBody param: LisPathologyServiceTestResultRequest
    ): BaseResponse {
        return BaseResponse(lisPathologyServiceTestResultService.save(registerOrderNumber, serviceId, param))
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID
    ): BaseResponse {
        return BaseResponse(lisPathologyServiceTestResultService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(lisPathologyServiceTestResultService.deliveryResult(registerOrderNumber))
    }
}
