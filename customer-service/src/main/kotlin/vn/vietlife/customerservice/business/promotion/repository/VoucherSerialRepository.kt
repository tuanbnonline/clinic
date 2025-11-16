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
        select vs.*, vp.issued_date
        from hms.voucher_serial vs
            join hms.voucher v on v.id = vs.voucher_id and v.is_active = true and v.is_deleted = false
            left join hms.voucher_publish vp on vp.id = vs.voucher_publish_id
        where (coalesce(:#{#search.keyword},null) is null 
                        or lower(vs.serial) like concat('%', lower(:#{#search.keyword}),'%') 
                        or lower(v.code) like concat('%', lower(:#{#search.keyword}),'%') 
                )
        and (coalesce(:#{#search.voucherCode},null) is null or lower(v.code) like concat('%',lower(:#{#search.voucherCode}) ,'%') )
        and (coalesce(:#{#search.voucherId},null) is null or v.id = :#{#search.voucherId} )
        and (coalesce(:#{#search.voucherSerialId},null) is null or vs.id = :#{#search.voucherSerialId} )
        and (coalesce(:#{#search.serial},null) is null or lower(vs.serial) like concat('%', lower(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.used},null) is null or vs.used = :#{#search.used} )
    """, nativeQuery = true
    )
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialProjection>
    fun findAllByVoucherIdAndUsed(voucherId: UUID, used: Boolean): MutableList<VoucherSerial>

    fun findBySerial(serial: String): VoucherSerial?

    fun findBySerialAndUsedFalse(serial: String): VoucherSerial?

//    fun findByIdAndIsDeletedFalse(serialId: UUID): VoucherSerial?

}