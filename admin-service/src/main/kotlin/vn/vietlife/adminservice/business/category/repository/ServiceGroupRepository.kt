package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.ServiceGroupDTO
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import java.util.*

@Repository
interface ServiceGroupRepository : ICategoryHasCodeRepository<ServiceGroup> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceGroupDTO(
            sg,c1
        ) 
        FROM ServiceGroup sg
            LEFT JOIN Category c1 ON sg.typeId = c1.id AND c1.isActive = true AND c1.isDeleted = false
        where
         (:#{#searchModel.id} IS NULL OR sg.id IN :#{#searchModel.id})
        AND (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sg.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', sg.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND (:#{#searchModel.codes} IS NULL OR sg.code IN :#{#searchModel.codes})
        AND (COALESCE(:#{#searchModel.isActive}, NULL) IS NULL OR sg.isActive = :#{#searchModel.isActive})
        AND sg.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceGroupDTO>

    @Query(
        """
        SELECT c.name FROM Category c
            JOIN ServiceGroup sg ON sg.typeId = c.id AND c.isDeleted = false AND c.isActive = true
        WHERE sg.id = :groupId AND sg.isDeleted = false AND sg.isActive = true 
    """
    )
    fun getGroupTypeName(groupId: UUID): String?
}