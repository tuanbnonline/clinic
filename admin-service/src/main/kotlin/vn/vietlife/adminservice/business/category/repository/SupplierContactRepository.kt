package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierContactDTO
import vn.vietlife.adminservice.business.category.entity.SupplierContact

interface SupplierContactRepository : JpaRepository<SupplierContact, Long> {

    @Query(
        """
        select sc from SupplierContact sc
    """
    )
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierContactDTO>
}