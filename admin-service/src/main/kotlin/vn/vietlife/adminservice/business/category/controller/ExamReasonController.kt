package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.service.impl.ExamReasonService
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.string.StringFormat

@RestController
@RequestMapping("/api/v1/exam-reason")
class ExamReasonController(
    private val examReasonService: ExamReasonService,
) {
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(examReasonService.findById(id))
    }

    @GetMapping("/active")
    fun findActive() = BaseResponse(examReasonService.findActive())
}