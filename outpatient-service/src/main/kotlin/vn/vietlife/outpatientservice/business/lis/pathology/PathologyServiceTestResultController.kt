package vn.vietlife.outpatientservice.business.lis.pathology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/pathology")
class PathologyServiceTestResultController(//XN Giai Phau Benh
    val pathologyServiceTestResultService: PathologyServiceTestResultService
) {

    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
    ): Any {
        return BaseResponse(
            pathologyServiceTestResultService.findDetailByResultHeaderIdNumberAndServiceId(
                resultHeaderId, serviceId
            )
        )
    }

    //Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: PathologyServiceTestResultRequest
    ): Any {
        return BaseResponse(
            pathologyServiceTestResultService.save(
                resultHeaderId,
                serviceId,
                param,
                resultHeaderAttachFile
            )
        )
    }

    //Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ): Any {
        return BaseResponse(pathologyServiceTestResultService.confirmResult(resultHeaderId, serviceId))
    }

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
    ): Any {
        return BaseResponse(pathologyServiceTestResultService.deliveryResult(resultHeaderId))
    }
}
