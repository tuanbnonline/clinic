package vn.vietlife.outpatientservice.business.lis.lis_test_result

import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.OutServiceSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.ReportedOutService
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.SendOutService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lis-test-result")
class OutServiceController(
    private val lisTestResultService: LisTestResultService, private val lisSpecimenService: LabSpecimenService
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
        return BaseResponse(lisTestResultService.searchOutService(searchModel, pageable))
    }

    // GUI XN NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/send")
    fun sendOutService(
        @PathVariable registerOrderNumber: String, @RequestBody param: SendOutService
    ): BaseResponse {
        return BaseResponse(lisTestResultService.sendOutService(registerOrderNumber, param))
    }

    //Nhan KQ XN GUI NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/reported")
    fun reportedOutService(
        @PathVariable registerOrderNumber: String, @ModelAttribute param: ReportedOutService
    ): BaseResponse {
        return BaseResponse(lisTestResultService.reportedOutService(registerOrderNumber, param))
    }

    //Tra KQ Xet nghiem GUI NGOAI
    @PostMapping("/out-service/{registerOrderNumber}/delivery")
    fun deliveryOutService(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(lisTestResultService.deliveryOutService(registerOrderNumber))
    }
}
