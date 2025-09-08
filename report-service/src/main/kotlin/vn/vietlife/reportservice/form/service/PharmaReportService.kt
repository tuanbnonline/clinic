package vn.vietlife.reportservice.form.service

import org.jooq.DSLContext
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.jooq.hms.tables.references.PATIENT

@Service
class PharmaReportService(
    private val dslContext: DSLContext
) {
    fun getAllCustomers(): List<Map<String, Any>> {
        return dslContext.select()
            .from(PATIENT)
            .fetchMaps()
    }

}