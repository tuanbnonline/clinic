package vn.vietlife.paraclinicalservice.lab.pathology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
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
    ) = BaseResponse(
        pathologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        )
    )

    //Luu lai
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: PathologyServiceTestResultRequest
    ): Any {
        pathologyServiceTestResultService.save(
            resultHeaderId,
            serviceId,
            param,
            resultHeaderAttachFile
        )

        return BaseResponse(
            pathologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
                resultHeaderId, serviceId
            ))
    }
    //Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}/draft")
    fun saveTemporarily(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: PathologyServiceTestResultRequest
    ): Any {
        pathologyServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(
            pathologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
                resultHeaderId,
                serviceId
            )
        )
    }

    //Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: PathologyServiceTestResultRequest
    ): Any{
        pathologyServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(pathologyServiceTestResultService.confirmResult(resultHeaderId, serviceId))
    }

    //Huy Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/cancel-confirmation/{serviceId}")
    fun cancelConfirmationResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ) = BaseResponse(pathologyServiceTestResultService.cancelConfirmationResult(resultHeaderId, serviceId))


    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(pathologyServiceTestResultService.deliveryResult(resultHeaderId))

    //huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(pathologyServiceTestResultService.cancelResult(resultHeaderId))
}
