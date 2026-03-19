package vn.vietlife.outpatientservice.business.register.repository

import vn.vietlife.outpatientservice.business.register.dto.request.RegisterVitalSignSearch
import java.time.LocalDateTime

interface RegisterRepositoryCustom {

    fun buildRegisterVitalSignSql(
        searchModel: RegisterVitalSignSearch,
        fromDate: LocalDateTime,
        toDate: LocalDateTime,
        params: MutableList<Any>
    ): String
}