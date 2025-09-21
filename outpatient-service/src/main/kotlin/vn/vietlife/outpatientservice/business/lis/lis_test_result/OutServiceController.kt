package vn.vietlife.outpatientservice.business.lis.lis_test_result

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
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OutServiceSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.ReportedOutServiceRequest
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.SentOutServiceRequest
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lis-test-result")
class OutServiceController(
    private val outServiceService: OutServiceService
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }


    //Xet nghiem GUI NGOAI
    @GetMapping("/out-service/search")
    fun searchOutService(
        searchModel: OutServiceSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(outServiceService.searchOutService(searchModel, pageable))
    }

    //Xet nghiem GUI NGOAI
    @GetMapping("/out-service/{registerOrderNumber}/detail")
    fun getDetailOutService(
        @PathVariable registerOrderNumber: String
    ): Any {
        return BaseResponse(outServiceService.getDetailOutService(registerOrderNumber))
    }

    // GUI XN NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/send")
    fun sendOutService(
        @PathVariable registerOrderNumber: String, @RequestBody param: SentOutServiceRequest
    ): BaseResponse {
        return BaseResponse(outServiceService.sendOutService(registerOrderNumber, param))
    }

    //Nhan KQ XN GUI NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/reported")
    fun reportedOutService(
        @PathVariable registerOrderNumber: String,
        @RequestPart attachFiles: List<MultipartFile>,
        @RequestPart param: ReportedOutServiceRequest
    ): BaseResponse {
        return BaseResponse(outServiceService.reportedOutService(registerOrderNumber, param, attachFiles))
    }

    //Tra KQ Xet nghiem GUI NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/delivery")
    fun deliveryOutService(
        @PathVariable registerOrderNumber: String,
        @RequestPart(required = false) attachFiles: List<MultipartFile>?,
        @RequestPart(required = false) param: ReportedOutServiceRequest
    ): BaseResponse {
        outServiceService.reportedOutService(registerOrderNumber, param, attachFiles)
        return BaseResponse(outServiceService.deliveryOutService(registerOrderNumber))
    }
}
