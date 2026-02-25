package vn.vietlife.paraclinicalservice.lab.routine

import com.fasterxml.jackson.databind.ObjectMapper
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
import vn.vietlife.paraclinicalservice.lab.shared.dto.ResultCancelReasonRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

//@Permission(Action.VIEW, Action.EDIT)
@RestController
@RequestMapping("${ENDPOINT_PREFIX}${LAB_RESOURCE}/routine")
// Routine (Xet nghiem thuong quy)->  SINH HOA, HUYET HOC, NUOC TIEU, MIEN DICH
class RoutineServiceTestResultController(
    private val routineServiceTestResultService: RoutineServiceTestResultService,
    private val objectMapper: ObjectMapper
) {
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        binder.registerCustomEditor(String::class.java, StringTrimmerEditor(true))
    }

    @GetMapping("/search")
    fun searchTestResult(
        searchModel: RoutineTestResultLabSearch, pageable: Pageable
    ) = BaseResponse(routineServiceTestResultService.searchTestResult(searchModel, pageable))

    @GetMapping("/{resultHeaderId}")
    fun getResultHeaderByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
    ) = BaseResponse(routineServiceTestResultService.getResultHeaderByResultHeaderId(resultHeaderId))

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
    @PutMapping("/{resultHeaderId}")
    fun saveTestResult(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart(required = true) metadata: RoutineTestResultRequest
    ): Any {
        routineServiceTestResultService.saveTestResult(
            resultHeaderId,
            metadata,
            resultHeaderAttachFiles
        )
        return BaseResponse(
            routineServiceTestResultService.getAllTestResultByResultHeaderId(resultHeaderId),
        )
    }

    //tra ket qua
    @PutMapping("/{resultHeaderId}/delivery")
    fun releaseResult(
        @PathVariable resultHeaderId: UUID,
    ): Any {
        return BaseResponse(routineServiceTestResultService.releaseResult(resultHeaderId))
    }

    //Huy ket qua
    @PutMapping("/{resultHeaderId}/cancel")
    fun cancelResult(
        @PathVariable resultHeaderId: UUID,
        @RequestBody param: ResultCancelReasonRequest
    ): Any {
        return BaseResponse(routineServiceTestResultService.cancelResult(resultHeaderId, param))
    }


    @GetMapping("/{resultHeaderId}/ref-parameter/{labAnalyzerId}")
    fun getAllRefParameterByResultHeaderIdAndLabAnalyzerId(
        @PathVariable resultHeaderId: UUID,
        @PathVariable labAnalyzerId: UUID,
    ): Any {
        return BaseResponse(
            routineServiceTestResultService.getAllRefParameterByResultHeaderIdAndLabAnalyzerId(
                resultHeaderId, labAnalyzerId
            )
        )
    }

    @GetMapping("/{resultHeaderId}/test-result")
    fun getAllTestResultByResultHeaderId(
        @PathVariable resultHeaderId: UUID,
    ): Any {
        return BaseResponse(
            routineServiceTestResultService.getAllTestResultByResultHeaderId(
                resultHeaderId
            )
        )
    }

    //Confirm  & unConfirm & Cancel chi tieu xet ngiem
    @PutMapping("/{resultHeaderId}/test-result")
    fun updateStatusTestResult(
        @PathVariable resultHeaderId: UUID, @RequestBody param: RoutineTestResultRequest
    ): Any {
        return BaseResponse(routineServiceTestResultService.updateStatusTestResult(resultHeaderId, param))
    }

    @PostMapping("/{resultHeaderId}/rerelease")
    fun rereleaseResult(
        @PathVariable resultHeaderId: UUID,
        @RequestPart(name = "resultHeaderAttachFile", required = false) resultHeaderAttachFiles: List<MultipartFile>?,
        @RequestPart(required = true) metadata: RoutineTestResultRequest
    ): Any {
        return BaseResponse(
            routineServiceTestResultService.rereleaseResult(
                resultHeaderId,
                metadata,
                resultHeaderAttachFiles
            )
        )
    }


}
