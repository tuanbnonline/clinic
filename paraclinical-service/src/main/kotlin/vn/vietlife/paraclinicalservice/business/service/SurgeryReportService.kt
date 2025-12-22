package vn.vietlife.paraclinicalservice.business.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.paraclinicalservice.business.dto.request.SurgeryReportRequest
import vn.vietlife.paraclinicalservice.business.dto.response.SurgeryReportResponseWithFiles
import vn.vietlife.paraclinicalservice.business.entity.SurgeryReport
import vn.vietlife.paraclinicalservice.business.exception.SurgeryReportNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.SurgeryReportRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.utils.feign.dto.request.file.DeleteAttachmentFeignRequest
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class SurgeryReportService(
    private val surgeryReportRepository: SurgeryReportRepository,
    private val fileClient: FileClient,
    private val jpaUtils: JpaUtils,
    private val surgeryResultHeaderService: ServiceResultHeaderService,
    private val surgeryProcedureService: ServiceResultProcedureService,
    private val requestUtils: RequestUtils,
) {

    fun getById(id: UUID): SurgeryReport {
        return surgeryReportRepository.findById(id)
            .orElseThrow { SurgeryReportNotFoundException("notFound", "Không tìm thấy trường trình") }
    }

    fun getByIdDetail(id: UUID) {

    }

    fun getByRegisterServiceId(registerServiceId: UUID): SurgeryReport {
        return SurgeryReport()
    }

    fun createSurgeryReport(request: SurgeryReportRequest): SurgeryReport {
        val resultHeader = surgeryResultHeaderService.getByRegisterServiceId(request.registerServiceId)


        val surgeryProcedure = surgeryProcedureService.getByResultHeaderIdDetail(resultHeader.id!!)

        val surgeryReport = request.toSurgeryReport().apply {
            reportCode = generateCode()
            surgeryDate = surgeryProcedure.procedureDatetime
            startTime = surgeryProcedure.startTime
            endTime = surgeryProcedure.endTime
            patientId = surgeryProcedure.patientId
            serviceResultProcedureId = surgeryProcedure.id
            serviceId = surgeryProcedure.serviceDetailId
            signedBy = requestUtils.getEmployeeId()
            signedAt = LocalDateTime.now()
            status = request.status
            anesthesiaMethod = surgeryProcedure.anesthesiaType
            surgicalMethod = surgeryProcedure.practiceMethod
        }
        surgeryReportRepository.save(surgeryReport)
        //Xu li file
        request.attachments?.let {
            fileClient.uploadLocalMultipleFiles(
                files = it,
                objectId = surgeryReport.id!!,
                objectType = ObjectType.SURGERY_REPORT
            )
        }

        return surgeryReport
    }

    fun updateSurgeryReport(id: UUID, request: SurgeryReportRequest) {
        getById(id).apply {
            diagnosisBefore = request.diagnosisBefore
            diagnosisAfter = request.diagnosisAfter
            indicationReason = request.indicationReason
            complication = request.complication
            surgeryBrief = request.surgeryBrief
            resultSummary = request.resultSummary
            recommendation = request.recommendation
            status = request.status
        }
        request.deleteAttachmentIds?.let {
            fileClient.delete(
                DeleteAttachmentFeignRequest(
                    ids = it
                )
            )
        }

        request.attachments?.let {
            fileClient.uploadLocalMultipleFiles(it, objectId = id, objectType = ObjectType.SURGERY_REPORT)
        }
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "PTT"
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("surgery_report")}".padStart(4, '0')
        return "${fixCode}-${dateCode}-${seq}".also {
            jpaUtils.increaseSeqByTableName("surgery_report")
        }
    }

    fun getByServiceResultProcedureId(serviceResultProcedureId: UUID): SurgeryReportResponseWithFiles? {
        val information = surgeryReportRepository.findFirstByRegisterServiceId(serviceResultProcedureId)
        val attachments =
            information?.getId()?.let {
                fileClient.getByObjectIdAndObjectType(it, ObjectType.SURGERY_REPORT).run {
                    if (status == HttpStatus.OK.value()) data else emptyList()
                }
            }
        return SurgeryReportResponseWithFiles(
            information = information,
            attachments = attachments,
        )
    }

}