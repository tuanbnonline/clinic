package vn.vietlife.paraclinicalservice.lab.routine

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
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.constant.LAB_RESOURCE
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/routine")
// Routine (Xet nghiem thuong quy)->  SINH HOA, HUYET HOC, NUOC TIEU, MIEN DICH
class RoutineServiceTestResultController(
    private val routineServiceTestResultService: RoutineServiceTestResultService, private val objectMapper: ObjectMapper
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    @GetMapping("/search")
    fun searchTestResult(
        searchModel: RoutineTestResultSearch, pageable: Pageable
    ) = BaseResponse(routineServiceTestResultService.searchTestResult(searchModel, pageable))

    @GetMapping("/{resultHeaderId}/detail")
    fun findDetailTestResultByRegisterOrderNumber(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(routineServiceTestResultService.findTestResultDetailByResultHeaderId(resultHeaderId))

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
        @RequestPart(required = true) metadata: RoutineTestResultRequest
    ): Any {
        return BaseResponse(routineServiceTestResultService.saveTestResult(resultHeaderId, metadata, attachFile))
    }


    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun deliveryResult(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(required = false) attachFile: List<MultipartFile>?,
        @RequestPart(required = true) metadata: RoutineTestResultRequest
    ): Any {
        routineServiceTestResultService.saveTestResult(resultHeaderId, metadata, attachFile)
        return BaseResponse(routineServiceTestResultService.deliveryResult(resultHeaderId))
    }

    //Huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID
    ): Any {
        return BaseResponse(routineServiceTestResultService.cancelResult(resultHeaderId))
    }

    @GetMapping("/{resultHeaderId}/detail/test-service-parameter")
    fun findAllTestServiceParameterByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
    ): Any {
        return BaseResponse(
            routineServiceTestResultService.findAllTestServiceParameterByResultHeaderId(
                resultHeaderId
            )
        )
    }

    //Confirm  & unConfirm & Cancel chi tieu xet ngiem
    @PutMapping("/{resultHeaderId}/detail/test-service-parameter")
    fun updateTestParameter(
        @PathVariable resultHeaderId: UUID, @RequestBody param: RoutineTestParameterRequest
    ): Any {
        return BaseResponse(routineServiceTestResultService.updateTestStatusServiceParameter(resultHeaderId, param))
    }

}
