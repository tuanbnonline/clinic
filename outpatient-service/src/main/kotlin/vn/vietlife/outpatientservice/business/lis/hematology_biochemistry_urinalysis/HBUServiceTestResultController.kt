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
import vn.vietlife.outpatientservice.business.lis.LAB_RESOURCE
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.sercurity.Action
import vn.vietlife.sercurity.Permission
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/hbu")
// SINH HOA, HUYET HOC, NUOC TIEU, MIEN DICH
class HBUServiceTestResultController(
    private val hbuServiceTestResultService: HBUServiceTestResultService, private val objectMapper: ObjectMapper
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


    @GetMapping("/{resultHeaderId}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable resultHeaderId: UUID,
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.findTestResultDetailByResultHeaderId(resultHeaderId))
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
    @PutMapping("/{resultHeaderId}/detail")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = true) metadata: HBUTestResultRequest
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.saveTestResult(resultHeaderId, metadata, attachFile))
    }


    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = true) metadata: HBUTestResultRequest
    ): BaseResponse {
        hbuServiceTestResultService.saveTestResult(resultHeaderId, metadata, attachFile)
        return BaseResponse(hbuServiceTestResultService.deliveryResult(resultHeaderId))
    }

    //Huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.cancelResult(resultHeaderId))
    }

    @GetMapping("/{resultHeaderId}/detail/test-service-parameter")
    fun findAllTestServiceParameterByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
    ): BaseResponse {
        return BaseResponse(
            hbuServiceTestResultService.findAllTestServiceParameterByResultHeaderId(
                resultHeaderId
            )
        )
    }

    //Confirm  & unConfirm & Cancel chi tieu xet ngiem
    @PutMapping("/{resultHeaderId}/detail/test-service-parameter")
    fun updateTestParameter(
        @PathVariable resultHeaderId: UUID, @RequestBody param: HBUTestParameterRequest
    ): BaseResponse {
        return BaseResponse(hbuServiceTestResultService.updateTestStatusServiceParameter(resultHeaderId, param))
    }


    //PHIEU IN MIEN DICH, NUOC TIEU, HUYET HOC, SINH HOA
    @GetMapping("/{resultHeaderId}/print")
    fun findTestResultByResultHeaderId(@PathVariable resultHeaderId: UUID): Any {
        return BaseResponse(hbuServiceTestResultService.findTestResultByResultHeaderId(resultHeaderId))
    }
}
