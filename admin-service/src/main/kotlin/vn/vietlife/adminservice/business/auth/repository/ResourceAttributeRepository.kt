package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.auth.entity.ResourceAttribute
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository
import java.util.*

interface ResourceAttributeRepository : ICategoryRepository<ResourceAttribute> {
    @Query("SELECT DISTINCT u FROM ResourceAttribute u")
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ResourceAttribute>

    fun findByResourceId(resourceId: UUID): List<ResourceAttribute>
}