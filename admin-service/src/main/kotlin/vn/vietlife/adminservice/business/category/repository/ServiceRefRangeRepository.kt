package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceRefRangeDTO
import vn.vietlife.adminservice.business.category.entity.ServiceRefRange

@Repository
interface ServiceRefRangeRepository : ICategoryRepository<ServiceRefRange> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceRefRangeDTO(
            c,s.name
        )
        from ServiceRefRange c
            left join Service s on c.serviceId = s.id and s.isDeleted = false and c.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', c.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', c.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and c.isDeleted = false and c.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceRefRangeDTO>
}