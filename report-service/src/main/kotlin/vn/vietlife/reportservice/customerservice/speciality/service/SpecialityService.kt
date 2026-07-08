package vn.vietlife.reportservice.customerservice.speciality.service

import org.springframework.transaction.annotation.Transactional
import jakarta.servlet.http.HttpServletResponse
import org.apache.poi.ss.usermodel.Row
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.customerservice.speciality.dto.response.NursingDetailDTO
import vn.vietlife.reportservice.customerservice.speciality.dto.response.SpecialityListDTO
import vn.vietlife.reportservice.customerservice.speciality.dto.response.SpecialityProjection
import vn.vietlife.reportservice.customerservice.speciality.dto.response.request.SearchSpecialityRequest
import vn.vietlife.reportservice.customerservice.speciality.repository.SpecialityRepository
import vn.vietlife.reportservice.customerservice.speciality.dto.response.toSpecialityListDTO
import vn.vietlife.reportservice.utils.DateRangeUtils
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.EasyExcelUtil.setLocalDate
import vn.vietlife.utils.FileUtils
import vn.vietlife.utils.GenericMapper
import vn.vietlife.utils.HttpResponseUtil
import java.io.OutputStream
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true) // P4: bao cao chi doc -> chay tren read-replica
class SpecialityService(
    val specialityRepository: SpecialityRepository,
) {

    fun export(search: SearchSpecialityRequest, response: HttpServletResponse) {

        val (fromDate, toDate) =
            DateRangeUtils.toDateTimeRange(
                search.fromDate,
                search.toDate
            )

        val firstList = EasyExcelUtil.validateAndGetFirstList(
            pageSize = 1000
        ) { page, size ->
            specialityRepository
                .export(fromDate, toDate, search, PageRequest.of(page, size))
                .content
        }

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "speciality.xlsx"
        )

        exportStreaming(fromDate, toDate, search, response.outputStream, firstList)
    }

    fun exportStreaming(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        search: SearchSpecialityRequest,
        outputStream: OutputStream,
        firstList: List<SpecialityProjection>) {

        val templateStream = FileUtils.loadExcelTemplate("/export-template/customer-service/speciality-template.xlsx")

        val maxDetail = specialityRepository.findMaxCareCount() ?: 0
        require(maxDetail <= 20) {
            "Số cột động vượt giới hạn cho phép (20)"
        }

        templateStream.use { template ->

            val writer = EasyExcelUtil.openStreamingWriter(outputStream, template)

            try {
                val sheet = EasyExcelUtil.getPoiSheet(writer)

                EasyExcelUtil.renderDynamicHeader(
                    sheet = sheet,
                    fixedColumnCount = 24,
                    detailHeaders = listOf(
                        "Ngày",
                        "Tháng",
                        "Năm",
                        "Nhân viên CS",
                        "Lưu ý trước khi chăm sóc bệnh nhân",
                        "Kết quả chăm sóc",
                        "Ghi chú chi tiết nội dung chăm sóc"
                    ),
                    maxDetail = maxDetail,
                    headerTitleProvider = {
                        "Lần ${it + 1} (Kế hoạch chăm sóc ngắn hạn)"
                    }
                )

                var rowIndex = 2

                EasyExcelUtil.streamBySlice(
                    pageSize = 1000,
                    fetcher = { page, size ->
                        if (page == 0) firstList
                        else specialityRepository
                            .export(fromDate, toDate, search, PageRequest.of(page, size))
                            .content
                    },
                    mapper = { list ->
                        mapToDTOList(list)
                    }
                )
                { dtoList ->

                    dtoList.forEach { dto ->

                        val row = sheet.getRow(rowIndex)
                            ?: sheet.createRow(rowIndex)

                        writeFixedColumns(
                            row = row,
                            dto = dto,
                            index = rowIndex - 1
                        )

                        writeDetailColumns(row, dto, maxDetail)

                        rowIndex++
                    }
                }

            } finally {
                writer.finish()
            }
        }
    }

    fun mapToDTOList(
        list: List<SpecialityProjection>
    ): List<SpecialityListDTO> {

        return GenericMapper.mapGroupedList(
            sources = list,
            keySelector = { it.getExamId() }
        ) { _, rows, index ->

            val first = rows.first()

            val detailList = rows
                .filter { (it.getDetailCount() ?: 0) > 0 }
                .sortedBy { it.getDetailCount() }
                .map {
                    NursingDetailDTO(
                        dayExamNursingDetailDate = it.getDayExamNursingDetailDate(),
                        monthExamNursingDetailDate = it.getMonthExamNursingDetailDate(),
                        yearExamNursingDetailDate = it.getYearExamNursingDetailDate(),
                        examNursingDetailEmployeeName = it.getExamNursingDetailEmployeeName(),
                        careCountNote = it.getCareCountNote(),
                        careCountResult = it.getCareCountResult(),
                        careCountDetailNote = it.getCareCountDetailNote()
                    )
                }

            SpecialityListDTO(
                index = index,
                examId = first.getExamId()?.toString(),

                dayCreatedAt = first.getDayCreatedAt(),
                monthCreatedAt = first.getMonthCreatedAt(),
                yearCreatedAt = first.getYearCreatedAt(),

                siteName = first.getSiteName(),
                feeNumber = first.getFeeNumber(),

                patientFullName = first.getPatientFullName(),
                patientDateOfBirth = first.getPatientDateOfBirth(),
                genderCategoryName = first.getGenderCategoryName(),
                patientPhoneNumber = first.getPatientPhoneNumber(),
                patientFullAddress = first.getPatientFullAddress(),

                serviceName = first.getServiceName(),
                specialityServiceName = first.getSpecialityServiceName(),
                serviceComboName = first.getServiceComboName(),

                departmentName = first.getDepartmentName(),
                doctorEmployeeName = first.getDoctorEmployeeName(),
                nurseEmployeeName = first.getNurseEmployeeName(),

                resourceVisitName = first.getResourceVisitName(),
                definitiveDiagnosis = first.getDefinitiveDiagnosis(),
                icdGroupName = first.getIcdGroupName(),
                nano = first.getNano(),

                careCount = first.getCareCount(),
                detailCount = detailList.size,
                nurseLevelName = first.getNurseLevelName(),

                dayAppointmentDate = first.getDayAppointmentDate(),
                monthAppointmentDate = first.getMonthAppointmentDate(),
                yearAppointmentDate = first.getYearAppointmentDate(),

                detailList = detailList
            )
        }
    }

    private fun writeFixedColumns(
        row: Row,
        dto: SpecialityListDTO,
        index: Int
    ) {
        row.createCell(0).setCellValue(index.toString())

        row.createCell(1).setCellValue(dto.dayCreatedAt ?: "")
        row.createCell(2).setCellValue(dto.monthCreatedAt ?: "")
        row.createCell(3).setCellValue(dto.yearCreatedAt ?: "")

        row.createCell(4).setCellValue(dto.siteName ?: "")
        row.createCell(5).setCellValue(dto.feeNumber ?: "")

        row.createCell(6).setCellValue(dto.patientFullName ?: "")
        row.setLocalDate(7, dto.patientDateOfBirth, 2)

        row.createCell(8).setCellValue(dto.genderCategoryName ?: "")
        row.createCell(9).setCellValue(dto.patientPhoneNumber ?: "")
        row.createCell(10).setCellValue(dto.patientFullAddress ?: "")

        row.createCell(11).setCellValue(
            listOf(dto.serviceName, dto.specialityServiceName)
                .firstOrNull { !it.isNullOrBlank() && it.lowercase() != "null" }
                ?.let { if (it == dto.specialityServiceName) "-$it" else it }
                ?: ""
        )

        row.createCell(12).setCellValue(dto.serviceComboName ?: "")
        row.createCell(13).setCellValue(dto.departmentName ?: "")
        row.createCell(14).setCellValue(dto.doctorEmployeeName ?: "")
        row.createCell(15).setCellValue(dto.nurseEmployeeName ?: "")
        row.createCell(16).setCellValue(dto.resourceVisitName ?: "")
        row.createCell(17).setCellValue(dto.definitiveDiagnosis ?: "")
        row.createCell(18).setCellValue(dto.icdGroupName ?: "")
        row.createCell(19).setCellValue(dto.nano ?: "")
        row.createCell(20).setCellValue(dto.nurseLevelName ?: "")
        row.createCell(21).setCellValue(dto.dayAppointmentDate ?: "")
        row.createCell(22).setCellValue(dto.monthAppointmentDate ?: "")
        row.createCell(23).setCellValue(dto.yearAppointmentDate ?: "")
    }

    private fun writeDetailColumns(
        row: Row,
        dto: SpecialityListDTO,
        maxDetail: Int
    ) {
        dto.detailList.take(maxDetail).forEachIndexed { i, d ->
            val startCol = 24 + i * 7

            row.createCell(startCol).setCellValue(d.dayExamNursingDetailDate ?: "")
            row.createCell(startCol + 1).setCellValue(d.monthExamNursingDetailDate ?: "")
            row.createCell(startCol + 2).setCellValue(d.yearExamNursingDetailDate ?: "")
            row.createCell(startCol + 3).setCellValue(d.examNursingDetailEmployeeName ?: "")
            row.createCell(startCol + 4).setCellValue(d.careCountNote ?: "")
            row.createCell(startCol + 5).setCellValue(d.careCountResult ?: "")
            row.createCell(startCol + 6).setCellValue(d.careCountDetailNote ?: "")
        }
    }

    fun searchSpeciality(
        search: SearchSpecialityRequest,
        pageable: Pageable
    ): Page<SpecialityListDTO> {
        val (fromDate, toDate) =
            DateRangeUtils.toDateTimeRange(
                search.fromDate,
                search.toDate
            )
        return specialityRepository.searchSpeciality(fromDate, toDate, search, pageable).map(SpecialityProjection::toSpecialityListDTO)
    }

}
