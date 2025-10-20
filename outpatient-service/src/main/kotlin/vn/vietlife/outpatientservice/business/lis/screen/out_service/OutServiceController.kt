package vn.vietlife.outpatientservice.business.lis.screen.out_service

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.sercurity.Action
import vn.vietlife.sercurity.Permission
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/out-service")
class OutServiceController(
    private val outServiceService: OutServiceService
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }


    //Xet nghiem GUI NGOAI
    @GetMapping("/search")
    fun searchOutService(
        searchModel: OutServiceSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(outServiceService.searchOutService(searchModel, pageable))
    }

    //Xet nghiem GUI NGOAI
    @GetMapping("/{resultHeaderId}/detail")
    fun getDetailOutService(
        @PathVariable resultHeaderId: UUID
    ): Any {
        return BaseResponse(outServiceService.getDetailOutService(resultHeaderId))
    }

    // GUI XN NGOAI
    @PostMapping("/{resultHeaderId}/send")
    fun sendOutService(
        @PathVariable resultHeaderId: UUID, @RequestBody param: SentOutServiceRequest
    ): BaseResponse {
        return BaseResponse(outServiceService.sendOutService(resultHeaderId, param))
    }

    //Nhan KQ XN GUI NGOAI
    @PostMapping("/{resultHeaderId}/reported")
    fun reportedOutService(
        @PathVariable resultHeaderId: UUID,
        @RequestPart attachFiles: List<MultipartFile>,
        @RequestPart param: ReportedOutServiceRequest
    ): BaseResponse {
        return BaseResponse(outServiceService.reportedOutService(resultHeaderId, param, attachFiles))
    }

    //Tra KQ Xet nghiem GUI NGOAI
    @PostMapping("/{resultHeaderId}/delivery")
    fun deliveryOutService(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(required = false) attachFiles: List<MultipartFile>?,
        @RequestPart(required = false) param: ReportedOutServiceRequest
    ): BaseResponse {
        outServiceService.reportedOutService(resultHeaderId, param, attachFiles)
        return BaseResponse(outServiceService.deliveryOutService(resultHeaderId))
    }
}
