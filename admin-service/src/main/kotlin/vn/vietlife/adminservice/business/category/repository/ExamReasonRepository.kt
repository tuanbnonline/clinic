package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ExamReasonCategoryDTO
import vn.vietlife.adminservice.business.category.entity.ExamReason

@Repository
interface ExamReasonRepository : ICategoryHasCodeRepository<ExamReason>, ExamReasonRepositoryCustom {
    @Query(
        """
            SELECT er FROM ExamReason er
            WHERE er.isDeleted = false
                AND unaccent(er.name) ILIKE unaccent(:#{#searchModel.name})
                AND unaccent(er.code) ILIKE unaccent(:#{#searchModel.code}) 
                AND (unaccent(er.name) ILIKE unaccent(:#{#searchModel.keyword}) or unaccent(er.name) ILIKE unaccent(:#{#searchModel.keyword}))
                AND (coalesce(:#{#searchModel.id},null) is null or er.id = :#{#searchModel.id})
                AND (
                      :#{#searchModel.ids} IS NULL
                   OR :#{#searchModel.ids.isEmpty()} = true
                   OR er.id IN (:#{#searchModel.ids})
                )
        """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ExamReason>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ExamReasonCategoryDTO(er) 
        FROM ExamReason er
        WHERE er.isDeleted = false AND er.isActive = true 
            AND (unaccent(er.code) LIKE unaccent(:keyword) OR unaccent(er.name) LIKE unaccent(:keyword)) 
        ORDER BY er.orderNum
    """
    )
    fun findActive(keyword: String): List<ExamReasonCategoryDTO>

    @Query(
        value = """
            SELECT MAX(CAST(SUBSTRING(code, 3) AS INTEGER))
            FROM system.sys_exam_reason
            WHERE code ~ '^ER[0-9]{6}$'
        """,
        nativeQuery = true
    )
    fun findMaxCodeNumber(): Int?
}
