package vn.vietlife.paraclinicalservice.lab.out_service

import jakarta.ws.rs.PUT
import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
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
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

//@Permission(Action.VIEW, Action.EDIT)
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
    ) = BaseResponse(outServiceService.searchOutService(searchModel, pageable))

    //Xet nghiem GUI NGOAI
//    @GetMapping("/status")
//    fun getAllStatus(
//        searchModel: OutServiceSearch, pageable: Pageable
//    ) = BaseResponse(outServiceService.getAllStatus())


    //Xet nghiem GUI NGOAI
    @GetMapping("/{resultHeaderId}/detail")
    fun getDetailOutService(
        @PathVariable resultHeaderId: UUID
    ) = BaseResponse(outServiceService.getDetailOutService(resultHeaderId))

    // GUI XN NGOAI
    @PostMapping("/{resultHeaderId}/send")
    fun splitSendOutService(
        @PathVariable resultHeaderId: UUID, @RequestBody param: SentOutServiceRequest
    ) = BaseResponse(outServiceService.sendOutService(resultHeaderId, param))

    //Nhan KQ XN GUI NGOAI
    @PostMapping("/{resultHeaderId}/reported")
    fun reportedOutService(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart param: ReportedOutServiceRequest
    ) = BaseResponse(outServiceService.reportedOutService(resultHeaderId, param, resultHeaderAttachFiles))


    //Tra KQ Xet nghiem GUI NGOAI
    @PostMapping("/{resultHeaderId}/delivery")
    fun deliveryOutService(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart(required = false) param: SignedOutServiceRequest
    ): BaseResponse<Unit> {
        return BaseResponse(outServiceService.deliveryOutService(resultHeaderId, param, resultHeaderAttachFiles))
    }

    // TACH DICH VU GUI NGOAI O MAN TIEP NHAN MAU
    @PostMapping("/split")
    fun splitSendOutService(
        @RequestBody param: SplitSendOutServiceRequest
    ) = BaseResponse(outServiceService.splitSendOutService(param))

    //Chuyen XN sang gui ngoai
    @PutMapping("/{registerOrderId}")
    fun moveRegisterOrderSendOut(
        @PathVariable registerOrderId: UUID,
        @RequestBody param: SentOutServiceRequest
    ) = BaseResponse(outServiceService.sendOutRegisterOrder(registerOrderId, param))
}
