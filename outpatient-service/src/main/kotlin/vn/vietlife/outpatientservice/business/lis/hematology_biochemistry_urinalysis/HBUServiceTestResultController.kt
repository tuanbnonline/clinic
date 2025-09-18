package vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.propertyeditors.StringTrimmerEditor
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.InitBinder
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
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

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


    //    const formData = new FormData();
//    if (attachFile) {
//        attachFile.forEach((file: Blob) => {
//            formData.append('attachFile', file);
//        });
//    }
//    formData.append('metadata', new Blob(
//    [JSON.stringify(param)],
//    { type: 'application/json' }
//    ));
    //Luu tam KQ
    @PutMapping("/{registerOrderNumber}/detail")
    fun saveTestResult(
        @PathVariable registerOrderNumber: String,
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = true) metadata: HBUTestResultRequest
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.saveTestResult(registerOrderNumber, metadata, attachFile))
    }


    //tra ket qua
    @PutMapping("/{registerOrderNumber}/delivery")
    fun deliveryResult(
        @PathVariable registerOrderNumber: String,
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = true) metadata: HBUTestResultRequest
    ): BaseResponse {
        hbuServiceTestResultService.saveTestResult(registerOrderNumber, metadata, attachFile)
        return BaseResponse(hbuServiceTestResultService.deliveryResult(registerOrderNumber))
    }

    //Huy ket qua
    @PutMapping("/{registerOrderNumber}/cancel")
    fun cancelResult(
        @PathVariable registerOrderNumber: String
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.cancelResult(registerOrderNumber))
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
        return BaseResponse(hbuServiceTestResultService.updateTestStatusServiceParameter(registerOrderNumber, param))
    }

}
