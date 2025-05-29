package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgDTO
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg

@Repository
interface EmployeePartnerOrgRepository : ICategoryRepository<EmployeePartnerOrg> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgDTO(
            c,'partnerName','orgName','specName'
        )
        from EmployeePartnerOrg c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerOrgDTO>
}