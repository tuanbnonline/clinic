package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPrice

@Repository
interface PharmaPriceRepository : ICategoryHasCodeRepository<PharmaPrice> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO(sp, s.name,c1.name,c2.name)
        FROM PharmaPrice sp
            LEFT JOIN Site s ON sp.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Category c1 ON sp.state = c1.id AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON sp.priceType = c2.id AND c2.isActive = true AND c2.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sp.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sp.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND (COALESCE(:#{#searchModel.keyword}, NULL) IS NULL 
                OR CAST(FUNCTION('unaccent', sp.docNum) AS STRING) ILIKE CAST(FUNCTION('unaccent', CONCAT('%', :#{#searchModel.keyword}, '%')) AS STRING)
                OR CAST(FUNCTION('unaccent', sp.description) AS STRING) ILIKE CAST(FUNCTION('unaccent', CONCAT('%', :#{#searchModel.keyword}, '%')) AS STRING)
            )
        AND (COALESCE(:#{#searchModel.isActive}, NULL) IS NULL OR sp.code = :#{#searchModel.isActive})
        AND sp.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaPriceDTO>

    @Query(
        """
        SELECT coalesce(max(fp.version),0)
        FROM PharmaPrice fp
        WHERE fp.isActive = true AND fp.isDeleted = false
    """
    )
    fun findCurrentVersion(): Long


}