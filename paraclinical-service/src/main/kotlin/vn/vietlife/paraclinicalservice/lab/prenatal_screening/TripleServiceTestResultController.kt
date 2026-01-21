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
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultCancelReasonRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/triple")
class TripleServiceTestResultController(//Triple Test Result
    val tripleServiceTestResultService: TripleServiceTestResultService
) {

    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable resultHeaderId: UUID, @PathVariable serviceId: UUID
    ) = BaseResponse(
        tripleServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        )
    )

    //Luu lai
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun save(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: TripleServiceTestResultRequest
    ): Any {
        tripleServiceTestResultService.save(
            resultHeaderId, serviceId, param, resultHeaderAttachFile
        )
        return BaseResponse(
            tripleServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
                resultHeaderId, serviceId
            )
        )
    }

    //Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}/draft")
    fun saveTemporarily(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: TripleServiceTestResultRequest
    ): Any {
        tripleServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId, param, resultHeaderAttachFile
        )
        return BaseResponse(
            tripleServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
                resultHeaderId, serviceId
            )
        )
    }

    //Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: TripleServiceTestResultRequest

    ): Any {
        tripleServiceTestResultService.saveTemporarily(
            resultHeaderId, serviceId, param, resultHeaderAttachFile
        )
        return BaseResponse(tripleServiceTestResultService.confirmResult(resultHeaderId, serviceId))
    }

    //Huy Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/cancel-confirmation/{serviceId}")
    fun cancelConfirmationResult(
        @PathVariable resultHeaderId: UUID, @PathVariable serviceId: UUID
    ) = BaseResponse(tripleServiceTestResultService.cancelConfirmationResult(resultHeaderId, serviceId))

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID
    ) = BaseResponse(tripleServiceTestResultService.releaseResult(resultHeaderId))

    //huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID, @RequestBody param: ResultCancelReasonRequest
    ) = BaseResponse(tripleServiceTestResultService.cancelResult(resultHeaderId, param))

    //tra lai kq
    @PostMapping("/{resultHeaderId}/rerelease/{serviceId}")
    fun rereleaseResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart(required = true) param: TripleServiceTestResultRequest
    ): Any {
        return BaseResponse(
            tripleServiceTestResultService.rereleaseResult(
                resultHeaderId, serviceId, param, resultHeaderAttachFiles
            )
        )
    }
}
