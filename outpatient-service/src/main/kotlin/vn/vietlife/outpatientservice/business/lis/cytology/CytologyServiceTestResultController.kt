package vn.vietlife.outpatientservice.business.lis.cytology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/lis-test-result/cytology")
class CytologyServiceTestResultController(//XN TBH
    val cytologyServiceTestResultService: CytologyServiceTestResultService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID
    ): BaseResponse {
        return BaseResponse(
            cytologyServiceTestResultService.findDetailByRegisterOrderNumber(
                registerOrderNumber,
                serviceId
            )
        )
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: CytologyTestResultRequest
    ): BaseResponse {
        return BaseResponse(
            cytologyServiceTestResultService.save(
                registerOrderNumber,
                serviceId,
                param,
                resultHeaderAttachFile
            )
        )
    }

    //Xac nhan ket qua
    @PutMapping("/{registerOrderNumber}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID
    ): Any {
        return BaseResponse(cytologyServiceTestResultService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): Any {
        return BaseResponse(cytologyServiceTestResultService.deliveryResult(registerOrderNumber))
    }
}
