package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import java.util.*

interface VoucherRepository : JpaRepository<Voucher, Long> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: Long,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Optional<Voucher>

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse(v.type,v.code,v.name) 
        from Voucher v
        where (coalesce(:#{#search.voucherTypeId},null) is null or v.type = :#{#search.voucherTypeId})
        and (coalesce(:#{#search.voucherName},null) is null or lower(v.name) like concat('%',lower(:#{#search.voucherName}) ,'%'))
        and (coalesce(:#{#search.voucherCode},null) is null or lower(v.code) like concat('%',lower(:#{#search.voucherCode}) ,'%'))
        and v.isActive = true
        group by v.code,v.type,v.name
    """
    )
    fun search(search: SearchVoucherRequest, pageable: Pageable): Page<VoucherResponse>
    fun findFirstByCodeAndIsActiveAndIsDeletedOrderByCreatedAtDesc(
        code: String,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Voucher?

    fun findAllByCodeAndIsActiveAndIsDeleted(
        code: String,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): MutableList<Voucher>
}