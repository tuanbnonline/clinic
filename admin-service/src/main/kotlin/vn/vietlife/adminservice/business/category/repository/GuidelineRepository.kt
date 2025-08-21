package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.GuidelineDTO
import vn.vietlife.adminservice.business.category.entity.Guideline
import java.util.*

interface GuidelineRepository : ICategoryRepository<Guideline> {
    @Query(
        """
        SELECT NEW vn.vietlife.adminservice.business.category.dto.response.GuidelineDTO(g, p) 
        FROM Guideline g
            LEFT JOIN Protocol p ON p.id = g.protocolId AND p.isActive = true AND p.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', g.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
            AND (COALESCE(:#{#searchModel.protocolId}, NULL) IS NULL OR p.id = :#{#searchModel.protocolId})
            AND g.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<GuidelineDTO>

    fun findByProtocolIdAndIsActiveTrueAndIsDeletedFalseOrderByOrderNum(protocolId: UUID): List<Guideline>
}