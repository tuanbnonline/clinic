package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineIcdRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedicineIcdDTO
import vn.vietlife.adminservice.business.category.entity.MedicineIcd

interface MedicineIcdRepository : ICategoryRepository<MedicineIcd> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineIcdDTO(
            c,m.name,ig.name,i.name
        )
        from MedicineIcd c
            left join Medicine m on c.medicineId = m.id and m.isActive = true and m.isDeleted = false
            left join IcdGroup ig on ig.id = c.icdGroup and ig.isActive=true and ig.isDeleted = false
            left join Icd i on i.id = c.icd and ig.isActive=true and ig.isDeleted = false
        where (coalesce(:#{#searchModel.code},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MedicineIcdDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineIcdDTO(
            c,m.name,ig.name,i.name
        )
        from MedicineIcd c
            left join Medicine m on c.medicineId = m.id and m.isActive = true and m.isDeleted = false
            left join IcdGroup ig on ig.id = c.icdGroup and ig.isActive=true and ig.isDeleted = false
            left join Icd i on i.id = c.icd and ig.isActive=true and ig.isDeleted = false
        where ( coalesce(:#{#search.medicineId},null) is null or  c.medicineId = :#{#search.medicineId})
        and c.isDeleted = false and c.isActive = true
    """
    )
    fun search(search: SearchMedicineIcdRequestDTO, pageable: Pageable): Page<MedicineIcdDTO>

}