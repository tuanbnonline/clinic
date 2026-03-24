package vn.vietlife.outpatientservice.business.register.repository

import org.springframework.stereotype.Repository
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.*

@Repository
interface RegisterServiceRepositoryCustom {

    fun buildExportSql(
        searchModel: SearchRegisterServiceRequest,
        servicePendingStatus: String,
        params: MutableList<Any>
    ): String

    fun buildExportSqlCoordination(
        searchModel: RegisterServiceCoordinationRequest,
        params: MutableList<Any>
    ): String

}