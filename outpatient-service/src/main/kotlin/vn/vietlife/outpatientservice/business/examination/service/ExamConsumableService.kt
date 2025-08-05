package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConsumableResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class ExamConsumableService(
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val objectMapper: ObjectMapper,
) {
    fun findByExam(examId: Long): ExamConsumableResponse? {
        val prescriptionId =
            examPrescriptionRepository.findIdByExamIdAndPharmaType(
                examId,
                FixedCategoryCode.PHARMA_TYPE_CONSUMABLE_CODE.code
            )
        val prescription =
            if (prescriptionId == null) null else examPrescriptionRepository.findById(prescriptionId).orElse(null)
        if (prescription == null) {
            return null
        }

        val prescriptionResponse: ExamConsumableResponse = objectMapper.convertValue(
            prescription,
            ExamConsumableResponse::class.java
        )
        if (prescriptionId != null) {
            prescriptionResponse.detail =
                examPrescriptionDetailRepository.findPrescriptionConsumables(prescriptionId)
        }

        return prescriptionResponse
    }

    fun saveExamPrescriptionConsumable(examId: Long, consumableRequest: ExamPrescriptionConsumableRequest) {
        val prescriptionId =
            examPrescriptionRepository.findIdByExamIdAndPharmaType(
                examId,
                FixedCategoryCode.PHARMA_TYPE_CONSUMABLE_CODE.code
            )
        var prescription =
            if (prescriptionId == null) null else examPrescriptionRepository.findById(prescriptionId).orElse(null)

        if (prescription == null) {
            val examPrescription = ExamPrescriptionEntity(
                consumableRequest,
                examId,
                generatePrescriptionCode()
            )
            prescription = examPrescriptionRepository.save(examPrescription)
        }

        val examPrescriptionDetail =
            ExamPrescriptionDetailEntity(consumableRequest, prescription.examId, prescription.id)

        examPrescriptionDetailRepository.save(examPrescriptionDetail)
    }

    fun deleteExamPrescriptionConsumable(examId: Long, consumableDetailId: Long) {
        val prescriptionId =
            examPrescriptionRepository.findIdByExamIdAndPharmaType(
                examId,
                FixedCategoryCode.PHARMA_TYPE_CONSUMABLE_CODE.code
            )
        val prescription =
            if (prescriptionId == null) null else examPrescriptionRepository.findById(prescriptionId).orElse(null)

        if (prescription == null) {
            return
        }

        examPrescriptionDetailRepository.deleteById(consumableDetailId)
    }

    fun generatePrescriptionCode(): String {
        val now = LocalDate.now()
        val fixCode = "MT"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = seqGenerateTableService.getByTableExamPrescription()
        val current = seq.currentSeq.toString().padStart(5, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$fixCode.$dateCode.$current"
    }
}