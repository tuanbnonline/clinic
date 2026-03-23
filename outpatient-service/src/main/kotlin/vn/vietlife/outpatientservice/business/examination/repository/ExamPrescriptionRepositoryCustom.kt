package vn.vietlife.outpatientservice.business.examination.repository

import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.examination.dto.request.PrescriptionHistoriesByRegisterSearch

@Repository
interface ExamPrescriptionRepositoryCustom {


    fun buildExportSql(
        searchModel: PrescriptionHistoriesByRegisterSearch,
        type: String,
        userStatus: String,
        params: MutableList<Any>
    ): String

}
