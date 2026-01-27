package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateCreateUpdateRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateSearchRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.AdviceTemplateService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/advice-template")
class AdviceTemplateController(
    private val adviceTemplateService: AdviceTemplateService
) {
    @GetMapping
    fun searchAdviceTemplate(search: AdviceTemplateSearchRequestDTO, pageable: Pageable) =
        BaseResponse(adviceTemplateService.searchAdviceTemplate(search, pageable))

    @PostMapping
    fun createAdviceTemplate(@RequestBody requestDTO: AdviceTemplateCreateUpdateRequestDTO) =
        BaseResponse(adviceTemplateService.createAdviceTemplate(requestDTO))

    @PutMapping("/{adviceTemplateId}")
    fun updateAdviceTemplate(@PathVariable adviceTemplateId: UUID, @RequestBody requestDTO: AdviceTemplateCreateUpdateRequestDTO) =
        BaseResponse(adviceTemplateService.updateAdviceTemplate(adviceTemplateId, requestDTO))

    @DeleteMapping("/{adviceTemplateId}")
    fun deleteAdviceTemplateById(@PathVariable adviceTemplateId: UUID) =
        BaseResponse(adviceTemplateService.deleteAdviceTemplateById(adviceTemplateId))

    @GetMapping("/{adviceTemplateId}")
    fun getAdviceTemplateById(@PathVariable adviceTemplateId: UUID) =
        BaseResponse(adviceTemplateService.getAdviceTemplateById(adviceTemplateId))


    @GetMapping("/speciality")
    fun getEmployeeSpecialityByEmployeeId() = BaseResponse(adviceTemplateService.getSpecialityList())
}