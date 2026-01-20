package vn.vietlife.paraclinicalservice.lab.cytology

import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse
import java.util.*
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultCancelReasonRequest

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/cytology")
class CytologyServiceTestResultController(//XN TBH
    val cytologyServiceTestResultService: CytologyServiceTestResultService
) {
    //@Permission(Action.VIEW)
    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ) = BaseResponse(
        cytologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
    )

    //Luu lai & Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun save(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: CytologyServiceTestResultRequest
    ): Any {
        cytologyServiceTestResultService.save(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(
            cytologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
                resultHeaderId,
                serviceId
            )
        )
    }

    //Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}/draft")
    fun saveTemporarily(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: CytologyServiceTestResultRequest
    ): Any {
        cytologyServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(
            cytologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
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
        @RequestPart(required = true) param: CytologyServiceTestResultRequest
    ): Any {
        cytologyServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(cytologyServiceTestResultService.confirmResult(resultHeaderId, serviceId))
    }

    //Huy Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/cancel-confirmation/{serviceId}")
    fun cancelConfirmationResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ) = BaseResponse(cytologyServiceTestResultService.cancelConfirmationResult(resultHeaderId, serviceId))

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(cytologyServiceTestResultService.releaseResult(resultHeaderId))

    //huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID,
        @RequestBody param: ResultCancelReasonRequest
    ) = BaseResponse(cytologyServiceTestResultService.cancelResult(resultHeaderId, param))

    @PostMapping("/{resultHeaderId}/rerelease/{serviceId}")
    fun rereleaseResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart(required = true) param: CytologyServiceTestResultRequest
    ): Any {
        return BaseResponse(
            cytologyServiceTestResultService.rereleaseResult(
                resultHeaderId,
                serviceId,
                param,
                resultHeaderAttachFiles
            )
        )
    }
}
