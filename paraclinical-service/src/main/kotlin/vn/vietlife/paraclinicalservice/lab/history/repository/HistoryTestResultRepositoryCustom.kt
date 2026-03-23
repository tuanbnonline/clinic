package vn.vietlife.paraclinicalservice.lab.history.repository

import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface HistoryTestResultRepositoryCustom {

    fun buildExportSql(
        registerId: UUID,
        searchKeyword: String? = null,
        params: MutableList<Any>
    ): String

}