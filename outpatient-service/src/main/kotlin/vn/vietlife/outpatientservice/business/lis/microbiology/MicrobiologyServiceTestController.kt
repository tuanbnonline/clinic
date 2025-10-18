package vn.vietlife.outpatientservice.business.lis.microbiology

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.sercurity.Action
import vn.vietlife.sercurity.Permission
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/microbiology")
class MicrobiologyServiceTestController(//XN Vi Sinh
    val microbiologyServiceTestService: MicrobiologyServiceTestService
) {

    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
    ): BaseResponse {
        return BaseResponse(
            microbiologyServiceTestService.findDetailByResultHeaderId(
                resultHeaderId,
                serviceId
            )
        )
    }


    //Luu tam
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = false) imageAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: MicrobiologyServiceTestRequest
    ): BaseResponse {
        return BaseResponse(
            microbiologyServiceTestService.save(
                resultHeaderId,
                serviceId, param,
                resultHeaderAttachFile,
                imageAttachFile
            )
        )
    }

    //Xac nhan ket qua
    @PutMapping("/{resultHeaderId}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
    ): BaseResponse {
        return BaseResponse(microbiologyServiceTestService.confirmResult(resultHeaderId, serviceId))
    }

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
    ): Any {
        return BaseResponse(microbiologyServiceTestService.deliveryResult(resultHeaderId))
    }
}
