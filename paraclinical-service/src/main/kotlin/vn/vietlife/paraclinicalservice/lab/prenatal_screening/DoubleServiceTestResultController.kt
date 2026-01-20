package vn.vietlife.paraclinicalservice.lab.prenatal_screening

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.paraclinicalservice.lab.microbiology.MicrobiologyServiceTestResultRequest
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultCancelReasonRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/double")
class DoubleServiceTestResultController(//Double Test Result
    val doubleServiceTestResultService: DoubleServiceTestResultService
) {

    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByresultHeaderId(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ) = BaseResponse(
        doubleServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
    )

    //Luu lai
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: DoubleServiceTestResultRequest
    ): Any {
        doubleServiceTestResultService.save(
            resultHeaderId,
            serviceId,
            param,
            resultHeaderAttachFile
        )
        return BaseResponse(
            doubleServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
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
        @RequestPart(required = true) param: DoubleServiceTestResultRequest
    ): Any {
        doubleServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(
            doubleServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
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
        @RequestPart(required = true) param: DoubleServiceTestResultRequest
    ): Any {
        doubleServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId,
            param, resultHeaderAttachFile
        )
        return BaseResponse(doubleServiceTestResultService.confirmResult(resultHeaderId, serviceId))
    }

    //Huy Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/cancel-confirmation/{serviceId}")
    fun cancelConfirmationResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ) = BaseResponse(doubleServiceTestResultService.cancelConfirmationResult(resultHeaderId, serviceId))

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID
    ) = BaseResponse(doubleServiceTestResultService.releaseResult(resultHeaderId))

    //huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID,
        @RequestBody param: ResultCancelReasonRequest
    ) = BaseResponse(doubleServiceTestResultService.cancelResult(resultHeaderId, param))
    //tra lai kq
    @PostMapping("/{resultHeaderId}/rerelease/{serviceId}")
    fun rereleaseResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart(required = true) param: DoubleServiceTestResultRequest
    ): Any {
        return BaseResponse(
            doubleServiceTestResultService.rereleaseResult(
                resultHeaderId,
                serviceId,
                param,
                resultHeaderAttachFiles
            )
        )
    }
}

