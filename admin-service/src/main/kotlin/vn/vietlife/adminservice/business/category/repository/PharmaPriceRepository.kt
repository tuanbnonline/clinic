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
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDTO(sp, s.name,c1.name,c2.name)
        from PharmaPrice sp
            left join Site s on sp.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Category c1 on sp.state = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on sp.priceType = c2.id and c2.isActive = true and c2.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(sp.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(sp.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.keyword},null) is null 
                or lower(function('unaccent', sp.docNum)) like concat('%',lower(function('unaccent', :#{#searchModel.keyword})),'%')
                or lower(function('unaccent', sp.description)) like concat('%',lower(function('unaccent', :#{#searchModel.keyword})),'%')
            )
        and (coalesce(:#{#searchModel.isActive},null) is null or sp.code = :#{#searchModel.isActive})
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


}