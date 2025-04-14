package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.MedicineIcdDTO
import vn.vietlife.adminservice.business.category.entity.MedicineIcd

interface MedicineIcdRepository : ICategoryRepository<MedicineIcd> {

    @Query(
        """
        select c from MedicineIcd c
        where (coalesce(:#{#searchModel.code},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<MedicineIcdDTO>

}