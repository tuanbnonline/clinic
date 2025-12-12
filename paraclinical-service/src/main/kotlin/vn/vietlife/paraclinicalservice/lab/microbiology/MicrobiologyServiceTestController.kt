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
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = false) imageAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: MicrobiologyServiceTestResultRequest
    ): BaseResponse<Any> {
        microbiologyServiceTestService.save(
            resultHeaderId,
            serviceId, param,
            resultHeaderAttachFile,
            imageAttachFile
        )
        return BaseResponse(
            microbiologyServiceTestService
                .findDetailByResultHeaderIdAndServiceId(
                    resultHeaderId, serviceId
                )
        )
    }

    //Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
    ) = BaseResponse(microbiologyServiceTestService.confirmResult(resultHeaderId, serviceId))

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
