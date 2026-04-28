package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherHistoryTotalProjectionDTO
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherProjection
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import java.util.*

interface VoucherRepository : JpaRepository<Voucher, UUID>, VoucherRepositoryCustom {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Optional<Voucher>

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse(v) 
        from Voucher v
        where (coalesce(:#{#search.voucherTypeId},null) is null or v.type = :#{#search.voucherTypeId})
        and (coalesce(:#{#search.voucherName},null) is null or lower(function('unaccent',v.name)) like concat('%',lower(function('unaccent',:#{#search.voucherName}) ) ,'%'))
        and (coalesce(:#{#search.voucherCode},null) is null or lower(v.code) like concat('%',lower(:#{#search.voucherCode}) ,'%'))
        and v.isActive = true
        and v.isDeleted = false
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


    @Query(
        """
        select  
                voucherType.name as typeName,
                v.code as code,
                v.name as name,
                v.id as id
        from hms.voucher v
            left join system.sys_category voucherType on voucherType.id = v.type and voucherType.is_active = true and voucherType.is_deleted = false
        where (coalesce(:#{#search.voucherCode},null) is null or lower(v.code) like concat('%',lower(:#{#search.voucherCode}) ,'%'))
        and (coalesce(:#{#search.voucherName},null) is null or unaccent(v.name) ilike concat('%',unaccent(:#{#search.voucherName}) ,'%'))
        and (coalesce(:#{#search.voucherTypeId},null) is null or v.type= :#{#search.voucherTypeId})
        and v.is_active = true
        and v.is_deleted = false
        
    """, nativeQuery = true
    )
    fun searchDetail(search: SearchVoucherRequest, pageable: Pageable): Page<VoucherProjection>

    @Query("""
        SELECT 
          SUM(voucher_history.total) AS totalPay,
          SUM(voucher_history.discount) AS totalDiscount
        FROM hms.voucher_history voucher_history
        WHERE voucher_history.voucher_id = :voucherId
        AND voucher_history.is_deleted = FALSE
    """, nativeQuery = true)
    fun getTotalAmount(
        @Param("voucherId") voucherId: UUID
    ): VoucherHistoryTotalProjectionDTO
}