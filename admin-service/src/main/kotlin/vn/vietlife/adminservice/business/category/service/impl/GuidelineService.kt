package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Guideline
import vn.vietlife.adminservice.business.category.repository.GuidelineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class GuidelineService(
    override val repository: GuidelineRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Guideline>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.GUIDELINE

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable) =
        repository.searchCommon(searchModel, pageable)

    fun findByProtocol(protocolId: UUID) =
        repository.findByProtocolIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNum(protocolId)
}