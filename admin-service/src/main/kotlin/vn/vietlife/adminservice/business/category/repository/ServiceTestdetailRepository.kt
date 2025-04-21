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
            c
        )
        from ServiceTestdetail c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceTestdetailDTO>
}