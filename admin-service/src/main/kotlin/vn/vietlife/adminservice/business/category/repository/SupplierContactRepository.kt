package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.SupplierContactDTO
import vn.vietlife.adminservice.business.category.entity.SupplierContact
import java.util.*

interface SupplierContactRepository : JpaRepository<SupplierContact, UUID> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.SupplierContactDTO(sc)
        FROM SupplierContact sc
        WHERE sc.supplierId = :#{#searchModel.supplierId}
        AND sc.isActive = true AND sc.isDeleted = false
    """
    )
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierContactDTO>

    fun deleteAllByIdNotIn(ids: List<UUID>): Long
}