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
        WHERE unaccent(r.code) ILIKE concat('%', unaccent(:#{#searchModel.code}), '%')
            AND unaccent(r.name) ILIKE concat('%', unaccent(:#{#searchModel.name}), '%')
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Resource>
    fun findByIsActiveTrue(): List<Resource>

    fun findByCode(code: String): Resource?
}