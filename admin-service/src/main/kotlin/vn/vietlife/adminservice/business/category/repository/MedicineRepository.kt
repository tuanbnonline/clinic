package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.MedicineDTO
import vn.vietlife.adminservice.business.category.entity.Medicine

interface MedicineRepository : ICategoryRepository<Medicine> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineDTO(
            c,'','','','','','','','',''
        ) 
        from Medicine c
        where (coalesce(:#{#searchModel.code},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<MedicineDTO>

}