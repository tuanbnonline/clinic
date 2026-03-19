package vn.vietlife.outpatientservice.business.examination.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examination.dto.request.NursingCareSearch
import vn.vietlife.outpatientservice.business.examination.service.ExamService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/exam")
class ExamController(
    private val examService: ExamService,
) {
    @GetMapping("/by-register-code")
    fun findByRegisterCode(registerCode: String) = BaseResponse(examService.findByRegisterCode(registerCode))

    @PatchMapping("/{examId}/protocol")
    fun saveExamProtocol(@PathVariable examId: UUID, @RequestBody data: Map<String, UUID>) =
        BaseResponse(examService.saveExamProtocol(examId, data["protocolId"] as UUID))

    @GetMapping("/nursing-cares")
    fun getNursingExams(searchModel: NursingCareSearch, pageable: Pageable) =
        BaseResponse(examService.getNursingExams(searchModel, pageable))

    @GetMapping("/{id}")
    fun getByExamId(@PathVariable id: UUID) = BaseResponse(examService.findById(id))

    @GetMapping("/nursing-cares/export")
    fun export(searchModel: NursingCareSearch, response: HttpServletResponse) = examService.exportJdbcStreamingNursingCares(searchModel, response)
}