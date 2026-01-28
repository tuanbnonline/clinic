package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateCreateUpdateRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.AdviceTemplateSearchRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.AdviceTemplate
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.AdviceTemplateRepository
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.utils.exception.NotFoundException
import java.util.UUID

@Service
class AdviceTemplateService(
    private val adviceTemplateRepository: AdviceTemplateRepository,
    private val categoryRepository : CategoryRepository,
    objectMapper: ObjectMapper,
): ACategoryService<AdviceTemplate>(adviceTemplateRepository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.ADVICE_TEMPLATE

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable) =
        repository.searchCommon(searchModel, pageable)

    fun searchAdviceTemplate(
        search: AdviceTemplateSearchRequestDTO,
        pageable: Pageable
    ): Page<AdviceTemplateSearchResponseDto> {

        return adviceTemplateRepository.searchAdviceTemplate(search,
            CategoryGroupCode.SPECIALITY.name,
            pageable)
        .map(AdviceTemplateSearchProjection::toDto)
    }

    @Transactional
    fun createAdviceTemplate(request: AdviceTemplateCreateUpdateRequestDTO) {

        val generatedCode = request.specialityId
            ?.let { specialityId ->
                categoryRepository.findById(specialityId)
                    .orElse(null)
                    ?.code
            }
            ?: UUID.randomUUID().toString()
        val entity = AdviceTemplate(
            specialityId = request.specialityId,
            advice = request.advice
        ).apply {
            code = generatedCode
        }

        adviceTemplateRepository.save(entity)
    }

    @Transactional
    fun updateAdviceTemplate(
        adviceTemplateId: UUID,
        request: AdviceTemplateCreateUpdateRequestDTO
    ) {
        val adviceTemplate = adviceTemplateRepository.findById(adviceTemplateId)
            .orElseThrow {
                NotFoundException("not found", "AdviceTemplate $adviceTemplateId không tồn tại")
            }

        val generatedCode = request.specialityId
            ?.let { specialityId ->
                categoryRepository.findById(specialityId)
                    .orElse(null)
                    ?.code
            }
            ?: UUID.randomUUID().toString()

        adviceTemplate.specialityId = request.specialityId
        adviceTemplate.advice = request.advice
        adviceTemplate.code = generatedCode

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
        val specialityList = categoryRepository.getListByGroupCode(CategoryGroupCode.SPECIALITY.name)
            if(specialityList.isEmpty()) {
                throw NotFoundException("not found", "specialityList không có")
            }
        return specialityList.toSpecialityDtoList()
    }
}

