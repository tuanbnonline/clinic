package vn.vietlife.reportservice.customerservice.speciality.service

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.customerservice.speciality.dto.response.NursingDetailDTO
import vn.vietlife.reportservice.customerservice.speciality.dto.response.SpecialityListDTO
import vn.vietlife.reportservice.customerservice.speciality.dto.response.SpecialityProjection
import vn.vietlife.reportservice.customerservice.speciality.repository.SpecialityRepository
import vn.vietlife.utils.EasyExcelUtil
import vn.vietlife.utils.EasyExcelUtil.setLocalDate
import vn.vietlife.utils.GenericMapper
import java.io.FileNotFoundException

@Service
class SpecialityService(
    val specialityRepository: SpecialityRepository,
) {

    fun export(): ByteArray? {
        val specialityProjectionList = this.specialityRepository.export(Pageable.unpaged()).content;
        val templateStream = this::class.java.getResourceAsStream("/export-template/customer-service/speciality-template.xlsx")
            ?: throw FileNotFoundException("Không tìm thấy speciality-template trong resources")
        val dtoList = mapToDTOList(specialityProjectionList)

        return EasyExcelUtil.writeExcelWithTemplate(
            templateStream = templateStream,
            sheetName = "Sheet1"
        ) { sheet ->

            EasyExcelUtil.renderDynamicColumns(
                sheet = sheet,
                data = dtoList,
                fixedColumnCount = 24,

                detailExtractor = { it.detailList },

                detailHeaders = listOf(
                    "Ngày",
                    "Tháng",
                    "Năm",
                    "Nhân viên CS",
                    "Lưu ý trước khi chăm sóc bệnh nhân",
                    "Kết quả chăm sóc",
                    "Ghi chú chi tiết nội dung chăm sóc"
                ),

                fixedWriter = { row, dto ->

                    row.createCell(0).setCellValue(dto.index?.toString() ?: "")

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
                },

                detailWriter = { row, startCol, d ->
                    row.createCell(startCol).setCellValue(d.dayExamNursingDetailDate ?: "")
                    row.createCell(startCol + 1).setCellValue(d.monthExamNursingDetailDate ?: "")
                    row.createCell(startCol + 2).setCellValue(d.yearExamNursingDetailDate ?: "")
                    row.createCell(startCol + 3).setCellValue(d.examNursingDetailEmployeeName ?: "")
                    row.createCell(startCol + 4).setCellValue(d.careCountNote ?: "")
                    row.createCell(startCol + 5).setCellValue(d.careCountResult ?: "")
                    row.createCell(startCol + 6).setCellValue(d.careCountDetailNote ?: "")
                },

                headerTitleProvider = { index ->
                    "Lần ${index + 1} (Kế hoạch chăm sóc ngắn hạn)"
                },

                headerRowIndex = 0,
                subHeaderRowIndex = 1,
                dataStartRowIndex = 2
            )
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


}
