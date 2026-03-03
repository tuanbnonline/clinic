package vn.vietlife.paymentservice.business.workingshiftcash.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.SearchWorkingShiftCashRequest
import java.time.LocalDateTime

@Repository
interface WorkingShiftCashRepositoryCustomer {

    fun buildExportSqlWorkingShiftCash(
        search: SearchWorkingShiftCashRequest,
        staffCloseShiftFrom: LocalDateTime?,
        staffCloseShiftTo: LocalDateTime?,
        params: MutableList<Any>
    ): String
}