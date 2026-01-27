package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateCreateUpdateRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateSearchRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.AdviceTemplate
import vn.vietlife.adminservice.business.category.repository.AdviceTemplateRepository
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.utils.exception.NotFoundException
import java.util.UUID

@Service
class AdviceTemplateService(
    private val adviceTemplateRepository: AdviceTemplateRepository,
) {

    fun searchAdviceTemplate(
        search: AdviceTemplateSearchRequestDTO,
        pageable: Pageable
    ): Page<AdviceTemplateSearchResponseDto> {

        return adviceTemplateRepository.searchAdviceTemplate(search,
            CategoryGroupCode.SPECIALITY.name,
            pageable)
        .map(AdviceTemplateSearchProjection::toDto)
    }

    fun createAdviceTemplate(request: AdviceTemplateCreateUpdateRequestDTO) {
        val entity = AdviceTemplate(
            specialityId = request.specialityId,
            advice = request.advice
        )
        adviceTemplateRepository.save(entity)
    }

    fun updateAdviceTemplate(
        adviceTemplateId: UUID,
        request: AdviceTemplateCreateUpdateRequestDTO
    ) {
        val adviceTemplate = adviceTemplateRepository.findById(adviceTemplateId)
            .orElseThrow {
                NotFoundException("not found", "AdviceTemplate $adviceTemplateId không tồn tại")
            }

        adviceTemplate.specialityId = request.specialityId
        adviceTemplate.advice = request.advice

        adviceTemplateRepository.save(adviceTemplate)
    }

    fun deleteAdviceTemplateById(adviceTemplateId: UUID) {
        val adviceTemplate = adviceTemplateRepository.findById(adviceTemplateId)
            .orElseThrow {
                NotFoundException("not found", "AdviceTemplate $adviceTemplateId không tồn tại")
            }

        adviceTemplate.isDeleted = true

        adviceTemplateRepository.save(adviceTemplate)
    }

    fun getAdviceTemplateById(adviceTemplateId: UUID): AdviceTemplateDetailResponseDto {
        val adviceTemplate = adviceTemplateRepository
            .getAdviceTemplateById(adviceTemplateId)
            ?: throw NotFoundException("not found", "AdviceTemplate $adviceTemplateId không tồn tại")
        return adviceTemplate.toDto()
    }

    fun getSpecialityList(): List<SpecialityResponseDto> {
        val specialityList = adviceTemplateRepository.getSpecialityList("CategoryGroupCode.SPECIALITY.code")
            if(specialityList.isEmpty()) {
                throw NotFoundException("not found", "specialityList không có")
            }
        return specialityList.toSpecialityDtoList()
    }
}

