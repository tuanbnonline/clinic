package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.AdviceTemplate
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryNotFoundException
import vn.vietlife.adminservice.business.category.repository.AdviceTemplateRepository
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class AdviceTemplateService(
    repository: AdviceTemplateRepository,
    private var adviceTemplateRepository: AdviceTemplateRepository,
    private val categoryRepository: CategoryRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<AdviceTemplate>(repository, objectMapper) {

    override val categoryType: CategoryType
        get() = CategoryType.ADVICE_TEMPLATE

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable) =
        repository.searchCommon(searchModel, pageable)

    override fun create(entity: AdviceTemplate): AdviceTemplate {
        //TODO: check đã tồn tại advice template gán vs chuyên khoa chưa, nếu có thì exception Chuyên khoa đã có lời khuyên
        //nếu không thì create, tương tự khi update
        val generatedCode = generatedCode(entity)

        //TODO: check đã tồn tại advice template gán vs chuyên khoa chưa, ếu có thì exception Chuyên khoa đã có lời khuyên
        //nếu không thì create
        val adviceTemplate = AdviceTemplate(
            specialityId = entity.specialityId,
            advice = entity.advice
        ).apply {
            code = generatedCode
        }

        return adviceTemplateRepository.save(adviceTemplate)
    }

    override fun update(id: UUID, entity: AdviceTemplate): AdviceTemplate {
        val savedAdviceTemplate = findById(id)
        val generatedCode = generatedCode(savedAdviceTemplate)
        entity.code = generatedCode
        return super.update(id, entity)
    }

    private fun generatedCode(entity: AdviceTemplate): String {
        val specialityId = entity.specialityId
            ?: throw CategoryNotFoundException(
                "specialityIdNotFound",
                "Chưa được gán với chuyên khoa"
            )

        val generatedCode: String = categoryRepository.findById(specialityId)
            .orElseThrow {
                CategoryNotFoundException(
                    "specialityNotFound",
                    "Không tìm thấy chuyên khoa"
                )
            }
            .code
            ?: throw CategoryNotFoundException(
                "specialityCodeNotFound",
                "Chuyên khoa chưa có mã code"
            )
        return generatedCode
    }

}

