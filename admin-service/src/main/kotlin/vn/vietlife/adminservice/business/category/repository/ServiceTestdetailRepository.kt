package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceTestdetailDTO
import vn.vietlife.adminservice.business.category.entity.ServiceTestdetail

@Repository
interface ServiceTestdetailRepository : ICategoryRepository<ServiceTestdetail> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceTestdetailDTO(
            c,s.name
        )
        from ServiceTestdetail c
            left join Service s on c.serviceId = s.id and s.isDeleted = false and c.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false and c.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceTestdetailDTO>
}