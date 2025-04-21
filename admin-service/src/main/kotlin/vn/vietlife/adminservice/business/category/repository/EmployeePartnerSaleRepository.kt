package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleDTO
import vn.vietlife.adminservice.business.category.entity.EmployeePartnerSale

@Repository
interface EmployeePartnerSaleRepository : ICategoryRepository<EmployeePartnerSale> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeePartnerSaleDTO(
            c,'partnerName',e.name,f.name
        ) 
        from EmployeePartnerSale c
            left join Employee e on e.id = c.employeeId and e.isActive = true and e.isDeleted = false
            left join Facility f on c.facilityId = f.id and f.isActive = true and f.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeePartnerSaleDTO>
}