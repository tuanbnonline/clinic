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
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceGroupDTO(
            sg,c1
        ) 
        from ServiceGroup sg
            left join Category c1 on sg.typeId = c1.id and c1.isActive = true and c1.isDeleted = false
        where
         (:#{#searchModel.id.isEmpty()} = false OR sg.id IN :#{#searchModel.id})
        and (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', sg.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', sg.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and (:#{#searchModel.codes} is null OR sg.code IN :#{#searchModel.codes})
        and (coalesce(:#{#searchModel.isActive},null) is null or sg.isActive = :#{#searchModel.isActive})
        and sg.isDeleted = false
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