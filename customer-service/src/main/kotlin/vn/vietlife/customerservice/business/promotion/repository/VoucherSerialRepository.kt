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
        select vs.*
        from hms.voucher_serial vs
            join hms.voucher v on v.id = vs.voucher_id and v.is_active = true and v.is_deleted = false and v.id = :#{#search.voucherId}
        where (coalesce(:#{#search.keyword},null) is null 
                        or lower(unaccent(vs.serial)) like concat('%', lower(unaccent(:#{#search.keyword})),'%') 
                        or lower(unaccent(v.code)) like concat('%', lower(unaccent(:#{#search.keyword})),'%') 
                )
        and (coalesce(:#{#search.voucherCode},null) is null or lower(unaccent(v.code)) like concat('%',lower(unaccent(:#{#search.voucherCode}) ,'%') )
        and (coalesce(:#{#search.serial},null) is null or lower(unaccent(vs.serial)) like concat('%', lower(unaccent(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.used},null) is null or vs.used = :#{#search.used} )
    """, nativeQuery = true
    )
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialProjection>
    fun findAllByVoucherIdAndUsed(voucherId: UUID, used: Boolean): MutableList<VoucherSerial>

    fun findBySerial(serial: String): VoucherSerial

}