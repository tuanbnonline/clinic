package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgDTO
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerOrg
import java.util.*

@Repository
interface EmployeePartnerOrgRepository : ICategoryRepository<EmployeePartnerOrg> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerOrgDTO(
            c,'partnerName','orgName','specName'
        )
        FROM EmployeePartnerOrg c
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerOrgDTO>

    fun findByPartnerIdAndIsDeletedFalseOrderByStartDate(partnerId: UUID, pageable: Pageable): Page<EmployeePartnerOrg>
}