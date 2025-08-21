package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineInteractionRequest
import vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO
import vn.vietlife.adminservice.business.category.entity.MedicineInteraction

interface MedicineInteractionRepository : ICategoryRepository<MedicineInteraction> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO(
            c,m.name,null,null,null,null
        )
        from MedicineInteraction c
            left join Pharma m on c.medicineId = m.id and m.isActive = true and m.isDeleted = false
        where  c.isDeleted = false
    """
    )
    override fun searchCommon(
        searchModel: SearchModel,
        pageable: Pageable,
    ): Page<MedicineInteractionDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO(
            mi,m.name,ig.code,ig.name,i.code,i.name
        )
        from MedicineInteraction mi
            left join Pharma m on mi.medicineId = m.id and m.isActive = true and m.isDeleted = false
            left join Icd i on i.id = mi.itemId and i.isActive=true and i.isDeleted = false
            left join IcdGroup ig on ig.id = mi.groupId and ig.isActive=true and ig.isDeleted = false
        where
            ( coalesce(:#{#search.medicineId},null) is null or  mi.medicineId = :#{#search.medicineId})
        and ( coalesce(:#{#search.index},null) is null or  mi.index = :#{#search.index})
        and ( coalesce(:#{#search.active},null) is null or  mi.isActive = :#{#search.active})
        and mi.isDeleted = false 
    """
    )
    fun searchIcdInteraction(search: SearchMedicineInteractionRequest, pageable: Pageable): Page<MedicineInteractionDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO(
            c,m.name,pg.code,pg.name,p.code,p.name
        )
        from MedicineInteraction c
            left join Pharma m on c.medicineId = m.id and m.isActive = true and m.isDeleted = false
            left join Pharma p on p.id = c.itemId and p.isActive=true and p.isDeleted = false
            left join PharmaGroup pg on pg.id = c.groupId and pg.isActive=true and pg.isDeleted = false
        where
            ( coalesce(:#{#search.medicineId},null) is null or  c.medicineId = :#{#search.medicineId})
        and ( coalesce(:#{#search.index},null) is null or  c.index = :#{#search.index})
        and ( coalesce(:#{#search.active},null) is null or  c.isActive = :#{#search.active})
        and c.isDeleted = false 
    """
    )
    fun searchMedicineInteraction(
        search: SearchMedicineInteractionRequest,
        pageable: Pageable
    ): Page<MedicineInteractionDTO>

}