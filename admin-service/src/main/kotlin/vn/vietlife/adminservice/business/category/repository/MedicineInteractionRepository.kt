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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO(
            c,m.name,null,null,null,null
        )
        FROM MedicineInteraction c
            LEFT JOIN Pharma m ON c.medicineId = m.id AND m.isActive = true AND m.isDeleted = false
        where  c.isDeleted = false
    """
    )
    override fun searchCommon(
        searchModel: SearchModel,
        pageable: Pageable,
    ): Page<MedicineInteractionDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO(
            mi,m.name,ig.code,ig.name,i.code,i.name
        )
        FROM MedicineInteraction mi
            LEFT JOIN Pharma m ON mi.medicineId = m.id AND m.isActive = true AND m.isDeleted = false
            LEFT JOIN Icd i ON i.id = mi.itemId AND i.isActive=true AND i.isDeleted = false
            LEFT JOIN IcdGroup ig ON ig.id = mi.groupId AND ig.isActive=true AND ig.isDeleted = false
        where
            ( coalesce(:#{#search.medicineId}, NULL) IS NULL or  mi.medicineId = :#{#search.medicineId})
        AND ( coalesce(:#{#search.index}, NULL) IS NULL or  mi.index = :#{#search.index})
        AND ( coalesce(:#{#search.active}, NULL) IS NULL or  mi.isActive = :#{#search.active})
        AND mi.isDeleted = false 
    """
    )
    fun searchIcdInteraction(search: SearchMedicineInteractionRequest, pageable: Pageable): Page<MedicineInteractionDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MedicineInteractionDTO(
            c,m.name,pg.code,pg.name,p.code,p.name
        )
        FROM MedicineInteraction c
            LEFT JOIN Pharma m ON c.medicineId = m.id AND m.isActive = true AND m.isDeleted = false
            LEFT JOIN Pharma p ON p.id = c.itemId AND p.isActive=true AND p.isDeleted = false
            LEFT JOIN PharmaGroup pg ON pg.id = c.groupId AND pg.isActive=true AND pg.isDeleted = false
        where
            ( coalesce(:#{#search.medicineId}, NULL) IS NULL or  c.medicineId = :#{#search.medicineId})
        AND ( coalesce(:#{#search.index}, NULL) IS NULL or  c.index = :#{#search.index})
        AND ( coalesce(:#{#search.active}, NULL) IS NULL or  c.isActive = :#{#search.active})
        AND c.isDeleted = false 
    """
    )
    fun searchMedicineInteraction(
        search: SearchMedicineInteractionRequest,
        pageable: Pageable
    ): Page<MedicineInteractionDTO>

}