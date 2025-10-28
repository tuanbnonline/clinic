package vn.vietlife.outpatientservice.business.examtemplate.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.ExamTemplateRequest
import vn.vietlife.outpatientservice.business.examtemplate.dto.request.SearchExamTemplate
import vn.vietlife.outpatientservice.business.examtemplate.service.ExamTemplateService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/exam-templates")
class ExamTemplateController(
    private val examTemplateService: ExamTemplateService,
) {
    @GetMapping
    fun search(searchExamTemplate: SearchExamTemplate, pageable: Pageable) =
        BaseResponse(examTemplateService.search(searchExamTemplate, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(examTemplateService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(examTemplateService.getByIdDetail(id))

    @PostMapping
    fun createTemplate(@RequestBody request: ExamTemplateRequest) =
        BaseResponse(examTemplateService.createTemplate(request))

    @PutMapping("/{id}")
    fun updateTemplate(@PathVariable id: UUID, @RequestBody request: ExamTemplateRequest) =
        BaseResponse(examTemplateService.updateTemplate(id, request))

    @DeleteMapping("/{id}")
    fun deleteTemplate(@PathVariable id: UUID) = BaseResponse(examTemplateService.deleteTemplate(id))
}