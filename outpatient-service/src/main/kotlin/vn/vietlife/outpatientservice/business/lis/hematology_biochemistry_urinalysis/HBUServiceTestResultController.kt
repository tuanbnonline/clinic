package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/lis-test-result/hbu")
// SINH HOA, HUYET HOC, NUOC TIEU
class HBUServiceTestResultController(
    private val hbuServiceTestResultService: HBUServiceTestResultService,
    private val objectMapper: ObjectMapper
) {
    @GetMapping("/search")
    fun searchTestResult(
        searchModel: HBUTestResultSearch, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.searchTestResult(searchModel, pageable))
    }


    @GetMapping("/{registerOrderNumber}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.findTestResultDetailByRegisterOrderNumber(registerOrderNumber))
    }


    //Luu tam KQ
    @PutMapping("/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = true) metadata: String? //JSON String HBUTestResultRequest
    ): BaseResponse {
        val param = metadata?.let { objectMapper.readValue(metadata, HBUTestResultRequest::class.java) }
        return BaseResponse(hbuServiceTestResultService.saveTestResult(registerOrderNumber, param!!, attachFile))
    }


    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.deliveryResult(registerOrderNumber))
    }

    @GetMapping("/{registerOrderNumber}/detail/test-service-parameter")
    fun findAllTestServiceParameterByRegisterOrderNumber(
        @PathVariable registerOrderNumber: String,
    ): BaseResponse {
        return BaseResponse(
            hbuServiceTestResultService.findAllTestServiceParameterByRegisterOrderNumber(
                registerOrderNumber
            )
        )
    }

    //Confirm  & unConfirm & Cancel chi tieu xet ngiem
    @PutMapping("/{registerOrderNumber}/detail/test-service-parameter")
    fun updateTestParameter(
        @PathVariable registerOrderNumber: String,
        @RequestBody param: HBUTestParameterRequest
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.confirmTestServiceParameter(registerOrderNumber, param))
    }

}
