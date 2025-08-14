package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierDTO
import vn.vietlife.adminservice.business.category.entity.Supplier
import java.util.*

interface SupplierRepository : JpaRepository<Supplier, UUID> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SupplierDTO(s)
        from Supplier s
        where (coalesce(:#{#searchModel.keyword},null) is null 
            or lower(s.name) like concat('%',lower(:#{#searchModel.keyword}),'%') 
            or lower(s.code) like concat('%',lower(:#{#searchModel.keyword}),'%')
            )
        and (coalesce(:#{#searchModel.orgName},null) is null or 
            lower(s.orgFullAddress) like concat('%',lower(:#{#searchModel.orgName}),'%') )
        and s.isDeleted = false
    """
    )
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierDTO>


}