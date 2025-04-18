package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierDTO
import vn.vietlife.adminservice.business.category.entity.Supplier

interface SupplierRepository : JpaRepository<Supplier, Long> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.SupplierDTO(s) from Supplier s
    """
    )
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierDTO>
}