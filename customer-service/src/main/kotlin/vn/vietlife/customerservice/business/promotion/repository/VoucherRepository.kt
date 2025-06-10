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


    @Query(
        """
        select  
                voucherType.name as typeName,
                mc.code as code,
                mc.name as name
        from voucher mc
            left join system.sys_category voucherType on voucherType.id = mc.type and voucherType.is_active = true and voucherType.is_deleted = false
        where (coalesce(:#{#search.voucherCode},null) is null or lower(mc.code) like concat('%',lower(:#{#search.voucherCode}) ,'%'))
        and (coalesce(:#{#search.voucherName},null) is null or lower(mc.name) like concat('%',lower(:#{#search.voucherName}) ,'%'))
        and (coalesce(:#{#search.voucherTypeId},null) is null or mc.type= :#{#search.voucherTypeId})
        and mc.is_active = true
        group by mc.code,mc.type,mc.name,voucherType.name
    """, nativeQuery = true
    )
    fun searchDetail(search: SearchVoucherRequest, pageable: Pageable): Page<VoucherProjection>
}