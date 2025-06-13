package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherSerialResponse
import vn.vietlife.customerservice.business.promotion.entity.VoucherSerial

interface VoucherSerialRepository : JpaRepository<VoucherSerial, Long> {

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.VoucherSerialResponse(vs,v)
        from VoucherSerial vs
            join Voucher v on v.id = vs.voucherId and v.isActive = true and v.isDeleted = false
        where (coalesce(:#{#search.keyword},null) is null 
                        or lower(vs.serial) like concat('%', lower(:#{#search.keyword}),'%') 
                        or lower(v.code) like concat('%', lower(:#{#search.keyword}),'%') 
                )
        and (coalesce(:#{#search.voucherCode},null) is null or lower(v.code) like concat('%',lower(:#{#search.voucherCode}) ,'%') )
        and (coalesce(:#{#search.serial},null) is null or lower(vs.serial) like concat('%', lower(:#{#search.serial}),'%') )
        and (coalesce(:#{#search.used},null) is null or vs.used = :#{#search.used} )
        order by v.version
    """
    )
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): Page<VoucherSerialResponse>
}