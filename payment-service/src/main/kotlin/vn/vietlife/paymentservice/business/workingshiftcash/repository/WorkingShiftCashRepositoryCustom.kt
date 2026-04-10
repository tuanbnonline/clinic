package vn.vietlife.paymentservice.business.workingshiftcash.repository

import org.springframework.stereotype.Repository
import vn.vietlife.paymentservice.business.workingshiftcash.dto.request.SearchWorkingShiftCashRequest
import java.time.LocalDateTime
import java.util.*

@Repository
interface WorkingShiftCashRepositoryCustom {

    fun buildExportSqlWorkingShiftCash(
        siteIdLogin: UUID?,
        search: SearchWorkingShiftCashRequest,
        staffCloseShiftFrom: LocalDateTime?,
        staffCloseShiftTo: LocalDateTime?,
        params: MutableList<Any>
    ): String
}