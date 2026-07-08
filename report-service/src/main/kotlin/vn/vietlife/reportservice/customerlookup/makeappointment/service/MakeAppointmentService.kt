package vn.vietlife.reportservice.customerlookup.makeappointment.service

import org.springframework.transaction.annotation.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.reportservice.customerlookup.makeappointment.dto.request.MakeAppointmentSearchRequest
import vn.vietlife.reportservice.customerlookup.makeappointment.dto.response.MakeAppointmentProjection
import vn.vietlife.reportservice.customerlookup.makeappointment.repository.MakeAppointmentRepository
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.RequestUtils

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class MakeAppointmentService(
    val makeAppointmentRepository: MakeAppointmentRepository,
    private val requestUtils: RequestUtils,
) {

    fun makeAppointmentSearch(
        searchModel: MakeAppointmentSearchRequest,
        pageable: Pageable,
    ): Page<MakeAppointmentProjection> {
        val (registerDateStart, registerDateEnd) =
            DateRangeUtils.toDateTimeRange(
                searchModel.registerDateStart,
                searchModel.registerDateEnd
            )
        return makeAppointmentRepository.makeAppointmentSearch(requestUtils.getSiteId(), registerDateStart, registerDateEnd, searchModel, pageable)
    }

    fun makeAppointmentExport(search: MakeAppointmentSearchRequest): ByteArray {
        val result = makeAppointmentSearch(search, Pageable.unpaged()).content
        val map = mutableMapOf<String, Any?>(
            "data" to result
        )
        return ExcelExporter.exportExcel(
            "makeAppointment.xlsx",
            map,
        )
    }

}
