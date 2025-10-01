package vn.vietlife.outpatientservice.business.examtemplate.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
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
    fun search(searchExamTemplate: SearchExamTemplate, pageable: Pageable): BaseResponse {
        return BaseResponse(examTemplateService.search(searchExamTemplate, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(examTemplateService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(examTemplateService.getByIdDetail(id))
    }

    @PostMapping
    fun createTemplate(@RequestBody request: ExamTemplateRequest): BaseResponse {
        return BaseResponse(examTemplateService.createTemplate(request))
    }

    @PutMapping("/{id}")
    fun updateTemplate(@PathVariable id: UUID, @RequestBody request: ExamTemplateRequest): BaseResponse {
        return BaseResponse(examTemplateService.updateTemplate(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteTemplate(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(examTemplateService.deleteTemplate(id))
    }

}