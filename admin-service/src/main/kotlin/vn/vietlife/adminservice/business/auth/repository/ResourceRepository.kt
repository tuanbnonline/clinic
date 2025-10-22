package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryRepository


interface ResourceRepository : ICategoryRepository<Resource> {
    @Query(
        """
        SELECT r FROM Resource r
        WHERE r.isDeleted = false AND r.isActive = true 
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Resource>
    fun findByIsActiveTrueAndIsDeletedFalse(): List<Resource>
}