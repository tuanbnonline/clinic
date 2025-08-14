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
        select new vn.vietlife.adminservice.business.category.dto.response.SupplierContactDTO(sc)
        from SupplierContact sc
        where sc.supplierId = :#{#searchModel.supplierId}
        and sc.isActive = true and sc.isDeleted = false
    """
    )
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): Page<SupplierContactDTO>

    fun deleteAllByIdNotIn(ids: List<UUID>): Long
}