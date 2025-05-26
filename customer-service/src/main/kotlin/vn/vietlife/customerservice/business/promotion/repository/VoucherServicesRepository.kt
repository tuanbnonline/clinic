package vn.vietlife.customerservice.business.promotion.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import vn.vietlife.customerservice.business.promotion.dto.response.VoucherServicesResponse
import vn.vietlife.customerservice.business.promotion.entity.VoucherServices

interface VoucherServicesRepository : JpaRepository<VoucherServices, Long> {
    fun deleteAllByVoucherCode(voucherCode: String)

    @Query(
        """
        select new vn.vietlife.customerservice.business.promotion.dto.response.VoucherServicesResponse(vs)
        from VoucherServices vs
        where vs.voucherCode = :voucherCode
    """
    )
    fun findAllByVoucherCodeDetail(voucherCode: String): List<VoucherServicesResponse>

}