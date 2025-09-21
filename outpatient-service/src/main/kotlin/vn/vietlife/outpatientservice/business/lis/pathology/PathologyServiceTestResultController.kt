package vn.vietlife.outpatientservice.business.lis.pathology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/lis-test-result/pathology")
class PathologyServiceTestResultController(//XN Giai Phau Benh
    val pathologyServiceTestResultService: PathologyServiceTestResultService
) {

    @GetMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
    ): Any {
        return BaseResponse(
            pathologyServiceTestResultService.findDetailByRegisterOrderNumberAndServiceId(
                registerOrderNumber, serviceId
            )
        )
    }

    //Luu tam
    @PutMapping("/{registerOrderNumber}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: PathologyServiceTestResultRequest
    ): Any {
        return BaseResponse(
            pathologyServiceTestResultService.save(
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
        return BaseResponse(pathologyServiceTestResultService.confirmResult(registerOrderNumber, serviceId))
    }

    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String,
    ): Any {
        return BaseResponse(pathologyServiceTestResultService.deliveryResult(registerOrderNumber))
    }
}
