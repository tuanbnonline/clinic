package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.stereotype.Repository
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.examination.dto.request.ExaminationSearch
import java.time.LocalDateTime
import java.util.*

@Repository
interface ExamRepositoryCustom {

    fun buildExportSql(
        examinationSearch: ExaminationSearch,
        examinationCode: String,
        feeStatus: FeeStatus,
        employeeId: UUID?,
        hasAllowedIds: Boolean,
        allowedIds: List<UUID>,
        registerDateFrom: LocalDateTime?,
        registerDateTo: LocalDateTime?,
        params: MutableList<Any>,
    ): String

}