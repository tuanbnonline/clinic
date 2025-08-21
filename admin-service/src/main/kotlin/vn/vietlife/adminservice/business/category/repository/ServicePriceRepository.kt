package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import java.util.*

@Repository
interface ServicePriceRepository : ICategoryHasCodeRepository<ServicePrice> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO(sp, s.name,c1.name,c2.name)
        FROM ServicePrice sp
            LEFT JOIN Site s ON sp.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Category c1 ON sp.state = c1.id AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON sp.priceType = c2.id AND c2.isActive = true AND c2.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sp.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sp.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND (COALESCE(:#{#searchModel.keyword}, NULL) IS NULL 
                OR LOWER(sp.docNum) ILIKE LOWER(CONCAT('%', :#{#searchModel.keyword}), '%')
                OR LOWER(sp.description) ILIKE LOWER(CONCAT('%', :#{#searchModel.keyword}), '%')
            )
        AND sp.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServicePriceDTO>

    @Query(
        """
        SELECT coalesce(max(sp.version),0)
        FROM ServicePrice sp
        WHERE sp.isActive = true AND sp.isDeleted = false
    """
    )
    fun findCurrentVersion(): Long

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServicePriceDTO(
            sp,s.name,state.name,priceType.name
        )
        FROM ServicePrice sp
            LEFT JOIN Site s ON sp.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Category state ON sp.state = sp.id AND state.isDeleted = false AND state.isActive = true
            LEFT JOIN Category priceType ON sp.priceType = priceType.id AND priceType.isDeleted = false AND priceType.isActive = true
        WHERE sp.id = :id
    """
    )
    fun findByIdDetail(id: UUID): ServicePriceDTO?

    @Query(
        """
        SELECT sp
        FROM ServicePrice sp
        WHERE sp.siteId = :siteId AND sp.priceType = :priceType
        AND sp.isActive = :isActive AND sp.isDeleted = :isDeleted
    """
    )
    fun findBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
        siteId: UUID,
        priceType: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): List<ServicePrice>


}