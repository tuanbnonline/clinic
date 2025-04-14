package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceGroupDTO
import vn.vietlife.adminservice.business.category.entity.ServiceGroup

@Repository
interface ServiceGroupRepository : ICategoryRepository<ServiceGroup> {

    @Query(
        """
        select d from ServiceGroup d
        where (coalesce(:#{#searchModel.name},null) is null or lower(d.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(d.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and d.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<ServiceGroupDTO>
}