package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.SiteDTO
import vn.vietlife.adminservice.business.category.entity.Site
import java.util.*


@Repository
interface SiteRepository : ICategoryHasCodeRepository<Site> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SiteDTO(
            c,c1.name,c2.name
        ) 
        from Site c
            left join Category c1 on c.siteTypeId = c1.id and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c.areaId = c2.id and c2.isDeleted = false and c2.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', c.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SiteDTO>

    fun findByIdAndIsDeletedFalseAndIsActiveTrue(siteId: UUID): Site?
}
