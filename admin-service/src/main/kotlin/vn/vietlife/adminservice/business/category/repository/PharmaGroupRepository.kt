package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaGroupResponse
import vn.vietlife.adminservice.business.category.entity.PharmaGroup

interface PharmaGroupRepository : ICategoryHasCodeRepository<PharmaGroup> {

    @Query(
        """
        select c from PharmaGroup c
        where (coalesce(:#{#searchModel.code},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaGroup>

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

}