package vn.vietlife.outpatientservice.business.lis.cytology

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

@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/cytology")
class CytologyServiceTestResultController(//XN TBH
    val cytologyServiceTestResultService: CytologyServiceTestResultService
) {
    @Permission(Action.VIEW)
    @GetMapping("/{resultHeaderId}/detail/{serviceId}")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ): BaseResponse {
        return BaseResponse(
            cytologyServiceTestResultService.findDetailByResultHeaderIdAndServiceId(
                resultHeaderId,
                serviceId
            )
        )
    }

    //Luu tam
    @Permission( Action.EDIT)
    @PutMapping("/{resultHeaderId}/detail/{serviceId}")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID,
        @RequestPart(required = false) resultHeaderAttachFile: List<MultipartFile>?,
        @RequestPart(required = true) param: CytologyTestResultRequest
    ): BaseResponse {
        return BaseResponse(
            cytologyServiceTestResultService.save(
                resultHeaderId,
                serviceId,
                param,
                resultHeaderAttachFile
            )
        )
    }

    //Xac nhan ket qua
    @Permission( Action.EDIT)
    @PutMapping("/{resultHeaderId}/confirm/{serviceId}")
    fun confirmResult(
        @PathVariable resultHeaderId: UUID,
        @PathVariable serviceId: UUID
    ): Any {
        return BaseResponse(cytologyServiceTestResultService.confirmResult(resultHeaderId, serviceId))
    }

    //tra ket qua
    @Permission( Action.EDIT)
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
    ): Any {
        return BaseResponse(cytologyServiceTestResultService.deliveryResult(resultHeaderId))
    }
}
