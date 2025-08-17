package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.SiteDTO
import vn.vietlife.adminservice.business.category.entity.LabMachine
import vn.vietlife.adminservice.business.category.entity.Site


@Repository
interface LabMachineRepository : ICategoryHasCodeRepository<LabMachine> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.LabMachineDTO(
            c,c1.code,c2.code,c3.code
        ) 
        from LabMachine c
            left join Category c1 on c.siteId = c1.id and c1.isDeleted = false and c1.isActive = true
            left join Category c2 on c.typeId = c2.id and c2.isDeleted = false and c2.isActive = true
            left join Category c3 on c.groupId = c3.id and c3.isDeleted = false and c3.isActive = true
        where 
         (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.typeCode},null) is null or lower(c2.code) like concat('%',lower(:#{#searchModel.typeCode}),'%'))
        and (coalesce(:#{#searchModel.groupId},null) is null or c.groupId = :#{#searchModel.name}) 
        and (coalesce(:#{#searchModel.groupCode},null) is null or lower(c3.code) like concat('%',lower(:#{#searchModel.groupCode}),'%'))
        and c.isDeleted = false and c.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<SiteDTO>
}
