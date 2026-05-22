package vn.vietlife.outpatientservice.business.register.dto.request

import java.time.LocalDate
import java.util.UUID

data class RegisterSaleLineSearch(
    var siteId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var registerDateFromDate: LocalDate? = null,
    var registerDateToDate: LocalDate? = null,
    var listDoctorId: List<UUID> = listOf(),
    var keyword: String? = null,
    var checkRunQueryNoExam: Boolean = true,
    var checkRunQueryHasExam: Boolean = true,
)