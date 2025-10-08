package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO
import vn.vietlife.adminservice.business.category.entity.PharmaPrice
import java.util.*

@Repository
interface PharmaPriceRepository : ICategoryHasCodeRepository<PharmaPrice> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO(sp, s.name,c1.name,c2.name)
        from PharmaPrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Category c1 on sp.state = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on sp.priceType = c2.id and c2.isActive = true and c2.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(sp.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(sp.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or lower(sp.docNum) like concat('%',lower(:#{#searchModel.keyword}),'%')
                or lower(sp.description) like concat('%',lower(:#{#searchModel.keyword}),'%')
            )
        and (coalesce(:#{#searchModel.isActive},null) is null or sp.isActive = :#{#searchModel.isActive})
        and sp.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaPriceDTO>

    @Query(
        """
        select coalesce(max(fp.version),0)
        from PharmaPrice fp
        where fp.isActive = true and fp.isDeleted = false
    """
    )
    fun findCurrentVersion(): Long

    @Query(
        """
        select coalesce(max(sp.version),0)
        from PharmaPrice sp
        where sp.siteId = :siteId and sp.priceType = :priceType 
        and sp.isActive = :isActive and sp.isDeleted = :isDeleted
    """
    )
    fun findCurrentVersionBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
        siteId: UUID,
        priceType: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): Long

    @Query(
        """
        select sp
        from PharmaPrice sp
        where sp.siteId = :siteId and sp.priceType = :priceType
        and sp.isActive = :isActive and sp.isDeleted = :isDeleted
    """
    )
    fun findBySiteIdAndPriceTypeAndIsActiveAndIsDeleted(
        siteId: UUID,
        priceType: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): List<PharmaPrice>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO(sp, s.name,state.name,priceType.name)
        from PharmaPrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Category state on sp.state = sp.id and state.isDeleted = false and state.isActive = true
            left join Category priceType on sp.priceType = priceType.id and priceType.isDeleted = false and priceType.isActive = true
        where sp.id = :id
        
    """
    )
    fun findByIdDetail(id: UUID): PharmaPriceDTO?
}