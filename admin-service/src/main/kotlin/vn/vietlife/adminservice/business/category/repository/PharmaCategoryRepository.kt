package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaCategoryDTO
import vn.vietlife.adminservice.business.category.entity.PharmaCategory

@Repository
interface PharmaCategoryRepository : ICategoryHasCodeRepository<PharmaCategory> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.PharmaCategoryDTO(
            c,pt
        )
        from PharmaCategory c
            left join PharmaType pt on c.pharmaTypeId = pt.id and pt.isActive = true and pt.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.isActive},null) is null or c.isActive = :#{#searchModel.isActive})
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PharmaCategoryDTO>
}