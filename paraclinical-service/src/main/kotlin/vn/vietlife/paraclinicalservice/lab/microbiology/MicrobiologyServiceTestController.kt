package vn.vietlife.paraclinicalservice.lab.microbiology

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
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/microbiology")
class MicrobiologyServiceTestController(//XN Vi Sinh
    val microbiologyServiceTestService: MicrobiologyServiceTestService
) {

    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
    ) = BaseResponse(
        microbiologyServiceTestService.findDetailByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
    )


    //Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun save(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = false) microObservationImageAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: MicrobiologyServiceTestResultRequest
    ): BaseResponse<Any> {
        microbiologyServiceTestService.save(
            resultHeaderId,
            serviceId, param,
            resultHeaderAttachFile,
            microObservationImageAttachFile
        )
        return BaseResponse(
            microbiologyServiceTestService
                .findDetailByResultHeaderIdAndServiceId(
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
        @RequestPart(required = false) microObservationImageAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: MicrobiologyServiceTestResultRequest
    ): Any {
        microbiologyServiceTestService.saveTemporarily(
            resultHeaderId,
            serviceId, param,
            resultHeaderAttachFile,
            microObservationImageAttachFile
        )
        return BaseResponse(
            microbiologyServiceTestService.findDetailByResultHeaderIdAndServiceId(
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
        @RequestPart(required = false) microObservationImageAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: MicrobiologyServiceTestResultRequest
    ): Any {
        microbiologyServiceTestService.saveTemporarily(
            resultHeaderId,
            serviceId, param,
            resultHeaderAttachFile,
            microObservationImageAttachFile
        )
        return BaseResponse(microbiologyServiceTestService.confirmResult(resultHeaderId, serviceId))
    }

    //Huy Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/cancel-confirmation/{serviceId}")
    fun cancelConfirmationResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ) = BaseResponse(microbiologyServiceTestService.cancelConfirmationResult(resultHeaderId, serviceId))

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(microbiologyServiceTestService.deliveryResult(resultHeaderId))

    //huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(microbiologyServiceTestService.cancelResult(resultHeaderId))
}
