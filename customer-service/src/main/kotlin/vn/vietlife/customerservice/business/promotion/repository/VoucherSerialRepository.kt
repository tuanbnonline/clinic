package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherSerialProjection
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial
import java.util.*

interface VoucherSerialRepository : JpaRepository<VoucherSerial, UUID> {

    @Query(
        """
        SELECT vs.*
        FROM hms.voucher_serial vs
            JOIN hms.voucher v ON v.id = vs.voucher_id AND v.is_active = true AND v.is_deleted = false AND v.id = :#{#search.voucherId}
        WHERE (COALESCE(:#{#search.keyword}, NULL) IS NULL 
                        OR LOWER(UNACCENT(vs.serial)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%'))) 
                        OR LOWER(UNACCENT(v.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.keyword}, '%'))) 
                )
        AND (COALESCE(:#{#search.voucherCode}, NULL) IS NULL OR LOWER(UNACCENT(v.code)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.voucherCode} , '%')))
        AND (COALESCE(:#{#search.serial}, NULL) IS NULL OR LOWER(UNACCENT(vs.serial)) ILIKE LOWER(UNACCENT(CONCAT('%', :#{#search.serial}, '%')))
        AND (COALESCE(:#{#search.used}, NULL) IS NULL OR vs.used = :#{#search.used})
    """, nativeQuery = true
    )
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialProjection>
    fun findAllByVoucherIdAndUsed(voucherId: UUID, used: Boolean): MutableList<VoucherSerial>

}