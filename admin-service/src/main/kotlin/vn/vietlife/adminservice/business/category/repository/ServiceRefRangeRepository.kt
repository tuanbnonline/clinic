package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceRefRangeDTO
import vn.vietlife.adminservice.business.category.entity.ServiceRefRange

@Repository
interface ServiceRefRangeRepository : ICategoryRepository<ServiceRefRange> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceRefRangeDTO(
            c,s.name
        )
        FROM ServiceRefRange c
            LEFT JOIN Service s ON c.serviceId = s.id AND s.isDeleted = false AND c.isActive = true
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false AND c.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceRefRangeDTO>
}