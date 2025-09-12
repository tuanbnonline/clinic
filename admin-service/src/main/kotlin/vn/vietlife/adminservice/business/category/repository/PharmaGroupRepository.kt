package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaGroupDTO
import vn.vietlife.adminservice.business.category.dto.response.PharmaGroupResponse
import vn.vietlife.adminservice.business.category.entity.PharmaGroup

interface PharmaGroupRepository : ICategoryHasCodeRepository<PharmaGroup> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaGroupDTO(c,p) 
        from PharmaGroup c 
            left join PharmaType p on c.pharmaTypeId = p.id and p.isDeleted = false and p.isActive = true
        where (coalesce(:#{#searchModel.code},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaGroupDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaGroupResponse(
            c,pt)
        from PharmaGroup c
            left join PharmaType pt on c.pharmaTypeId = pt.id and pt.isDeleted = false and c.isActive = true
        where c.isDeleted = false and c.isActive = true
    """
    )
    fun findAllDetails(): List<PharmaGroupResponse>

    @Query(
        """
        select pg 
        from PharmaGroup pg
        where pg.isDeleted = false 
        and (coalesce(:#{#searchModel.isActive},null) is null or pg.isActive = :#{#searchModel.isActive})
        and (coalesce(:#{#searchModel.code},null) is null or lower(pg.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.name},null) is null or lower(pg.name) like concat('%',lower(:#{#searchModel.name}),'%'))
    """
    )
    fun search(
        searchModel: SearchModel,
        pageable: Pageable
    ): Page<PharmaGroup>

}