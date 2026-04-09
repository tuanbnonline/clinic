package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.response.SiteDTO
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Site
import vn.vietlife.adminservice.business.category.repository.SiteRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.utils.RequestUtils
import java.util.*

@Service
class SiteService(
    override val repository: SiteRepository, objectMapper: ObjectMapper,
    private val requestUtils: RequestUtils,
    private val userService: UserService
) : ACategoryService<Site>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.SITE

    fun getById(siteId: UUID) = repository.findByIdAndIsDeletedFalseAndIsActiveTrue(siteId)

    fun getSitePacsCodeBySiteId(siteId: UUID): String? {
        return repository.getSitePacsCodeBySiteId(siteId)
    }

    fun getSitesByUserId(): List<SiteDTO> {
        return repository.getSitesByUserId(requestUtils.getUserId()!!)
    }

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SiteDTO> {
        val userId = requestUtils.getUserId()
        val siteId = requestUtils.getSiteId()
        //val isAdmin = userService.isCurrentUserAdmin()
        return repository.search(userId, siteId, searchModel, pageable)
    }
}
