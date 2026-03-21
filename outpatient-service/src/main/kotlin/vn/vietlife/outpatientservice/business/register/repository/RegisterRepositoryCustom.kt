package vn.vietlife.outpatientservice.business.register.repository

import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterSearchModel
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import java.time.LocalDateTime
import java.util.UUID

interface RegisterRepositoryCustom {

    fun buildRegisterVitalSignSql(
        searchModel: RegisterVitalSignSearch,
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        params: MutableList<Any>
    ): String

    fun buildRegisterSql(
        searchModel: RegisterSearchModel,
        examDocType: ExaminationDocType = ExaminationDocType.PRIMARY,
        feeStatus: FeeStatus = FeeStatus.PAID,
        siteId: UUID? = null,
        params: MutableList<Any>
    ): String
}