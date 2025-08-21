package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherProjection
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse
import vn.vietlife.customerservice.business.promotion.entity.Voucher
import java.util.*

interface VoucherRepository : JpaRepository<Voucher, UUID> {
    fun findByIdAndIsActiveAndIsDeleted(
        id: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false
    ): Optional<Voucher>

    @Query(
        """
        SELECT new vn.vietlife.customerservice.business.promotion.dto.response.VoucherResponse(v) 
        FROM Voucher v
        WHERE (COALESCE(:#{#search.voucherTypeId}, NULL) IS NULL OR v.type = :#{#search.voucherTypeId})
        AND (COALESCE(:#{#search.voucherName}, NULL) IS NULL OR CAST(FUNCTION('unaccent', v.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.voucherName}, '%')))
        AND (COALESCE(:#{#search.voucherCode}, NULL) IS NULL OR CAST(FUNCTION('unaccent', v.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#search.voucherCode}, '%')))
        AND v.isActive = true
        AND v.isDeleted = false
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
                voucherType.name AS typeName,
                mc.code AS code,
                mc.name AS name,
                mc.id AS id
        FROM hms.voucher mc
            LEFT JOIN system.sys_category voucherType ON voucherType.id = mc.type AND voucherType.is_active = true AND voucherType.is_deleted = false
        WHERE (COALESCE(:#{#search.voucherCode}, NULL) IS NULL OR LOWER(UNACCENT(mc.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.voucherCode}, '%')))
        AND (COALESCE(:#{#search.voucherName}, NULL) IS NULL OR LOWER(UNACCENT(mc.name)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.voucherName}, '%')))
        AND (COALESCE(:#{#search.voucherTypeId}, NULL) IS NULL OR mc.type= :#{#search.voucherTypeId})
        AND mc.is_active = true
    """, nativeQuery = true
    )
    fun searchDetail(search: SearchVoucherRequest, pageable: Pageable): Page<VoucherProjection>
}