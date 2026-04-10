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
            c,c1.name,c2.name,ad.fullName
        ) 
        from Site c
            left join Category c1 on c.siteTypeId = c1.id and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c.areaId = c2.id and c2.isDeleted = false and c2.isActive = true
            left join AdministrativeDivision ad on c.provinceId = ad.id and ad.isDeleted = false and ad.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.isActive},null) is null or c.isActive = :#{#searchModel.isActive})
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SiteDTO>

    fun findByIdAndIsDeletedFalseAndIsActiveTrue(siteId: UUID): Site?

    @Query(
        """
        select s.sitePacsCode 
        from Site s
        where (coalesce(:#{#siteId},null) is null or s.id = :#{#siteId})
        and s.isDeleted = false
    """
    )
    fun getSitePacsCodeBySiteId(siteId: UUID): String?


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SiteDTO(
            c,c1.name,c2.name,ad.fullName
        ) 
        from Site c
            left join Category c1 on c.siteTypeId = c1.id and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c.areaId = c2.id and c2.isDeleted = false and c2.isActive = true
            left join AdministrativeDivision ad on c.provinceId = ad.id and ad.isDeleted = false and ad.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.isActive},null) is null or c.isActive = :#{#searchModel.isActive})
        and c.isDeleted = false
        AND (
            :isSystemAdmin = true
            OR EXISTS (
                SELECT 1
                FROM UserDept userDeptsud
                JOIN UserDept userDeptCurrent 
                    ON userDeptsud.siteId = userDeptCurrent.siteId
                WHERE userDeptsud.siteId = c.id
                  AND userDeptCurrent.siteId = :siteId
            )
        )
    """
    )
    fun search(userId: UUID?,
               siteId: UUID?,
               searchModel: SearchModel,
               pageable: Pageable,
               isSystemAdmin: Boolean? = false
    ): Page<SiteDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SiteDTO(s)
        from Site s
            join UserDept ud on s.id = ud.siteId and ud.userId = :userId
        where s.isDeleted = false and s.isActive = true
        group by s.id
    """
    )
    fun getSitesByUserId(userId: UUID): List<SiteDTO>

}
