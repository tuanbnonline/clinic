package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ExamReasonCategoryDTO
import vn.vietlife.adminservice.business.category.entity.ExamReason

@Repository
interface ExamReasonRepository : ICategoryHasCodeRepository<ExamReason> {
    @Query(
        """
            SELECT er FROM ExamReason er
            WHERE CAST(FUNCTION('unaccent', er.code) AS STRING) ILIKE CAST(FUNCTION('unaccent', :#{#searchModel.code}) AS STRING)
                AND CAST(FUNCTION('unaccent', er.name) AS STRING) ILIKE CAST(FUNCTION('unaccent', :#{#searchModel.name}) AS STRING)
        """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ExamReason>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ExamReasonCategoryDTO(er) 
        FROM ExamReason er
        WHERE er.isDeleted = false AND er.isActive = true 
        ORDER BY er.orderNum
    """
    )
    fun findActive(): List<ExamReasonCategoryDTO>
}
