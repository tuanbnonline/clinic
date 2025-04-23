package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedicineDTO
import vn.vietlife.adminservice.business.category.entity.Medicine

interface MedicineRepository : ICategoryRepository<Medicine> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineDTO(
            m,mt.name,mg.name,c1.name,c2.name,'',c4.name,c5.name,c6.name,c7.name
        ) 
        from Medicine m
            left join MedicineType mt on mt.id = m.medType and mt.isActive = true and mt.isDeleted = false
            left join MedicineGroup mg on mg.id = m.medGroup and mg.isActive = true and mg.isDeleted = false
            left join Category c1 on c1.id = m.manufacturer and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = m.country and c2.isActive = true and c2.isDeleted = false
            
            left join Category c4 on c4.id = m.unitStorageId and c4.isActive = true and c4.isDeleted = false
            left join Category c5 on c5.id = m.unitUseId and c5.isActive = true and c5.isDeleted = false
            left join Category c6 on c6.id = m.dosageFormsId and c6.isActive = true and c6.isDeleted = false
            left join Category c7 on c7.id = m.pharmaPreparation and c7.isActive = true and c7.isDeleted = false
        where (coalesce(:#{#searchModel.code},null) is null or lower(m.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(m.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and m.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MedicineDTO>


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineDTO(
                m,mt.name,mg.name,c1.name,c2.name,'',c4.name,c5.name,c6.name,c7.name
        )
        from Medicine m
            left join MedicineType mt on mt.id = m.medType and mt.isActive = true and mt.isDeleted = false
            left join MedicineGroup mg on mg.id = m.medGroup and mg.isActive = true and mg.isDeleted = false
            left join Category c1 on c1.id = m.manufacturer and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = m.country and c2.isActive = true and c2.isDeleted = false
            
            left join Category c4 on c4.id = m.unitStorageId and c4.isActive = true and c4.isDeleted = false
            left join Category c5 on c5.id = m.unitUseId and c5.isActive = true and c5.isDeleted = false
            left join Category c6 on c6.id = m.dosageFormsId and c6.isActive = true and c6.isDeleted = false
            left join Category c7 on c7.id = m.pharmaPreparation and c7.isActive = true and c7.isDeleted = false
        where (coalesce(:#{#search.keyword},null) is null or (
                lower(m.code) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.name) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.strength) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.activePharmaIngredient) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(c5.name) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(mg.name) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(m.registerNumber) like concat('%',lower(:#{#search.keyword}),'%') 
            or lower(c1.name) like concat('%',lower(:#{#search.keyword}),'%') 
            ))
        and (coalesce(:#{#search.isInactive},null) is null or m.isActive != :#{#search.isInactive})
        and (coalesce(:#{#search.typeMedicineId},null) is null or m.medType = :#{#search.typeMedicineId})
        and (coalesce(:#{#search.groupMedicineId},null) is null or m.medGroup = :#{#search.groupMedicineId})
        and m.isDeleted = false
    """
    )
    fun search(search: SearchMedicineRequestDTO, pageable: Pageable): Page<MedicineDTO>

}