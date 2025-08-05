package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.outpatientservice.business.examination.constants.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.ExamConclusionPayload
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamConclusionRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ConclusionPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdResponse
import vn.vietlife.outpatientservice.business.examination.dto.toResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamIcdEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamConclusionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class ExamConclusionService(
    private val examConclusionRepository: ExamConclusionRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val objectMapper: ObjectMapper,
) {
    fun findByExam(examId: Long): ExamConclusionResponse? {
        val examConclusion = examConclusionRepository.findByExamId(examId) ?: return null
        val idcs = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.DEFINITIVE)
        val conclusion = ExamConclusionPayload(examConclusion, idcs.map { ExamIcdResponse(it) })

        val prescriptionId =
            examPrescriptionRepository.findIdByExamIdAndPharmaType(
                examId,
                FixedCategoryCode.PHARMA_TYPE_MEDICINE_CODE.code
            )
        val prescription =
            if (prescriptionId == null) null else examPrescriptionRepository.findById(prescriptionId).orElse(null)
        val prescriptionResponse: ExamConclusionResponse = conclusion.toResponse(
            objectMapper.convertValue(
                prescription,
                ConclusionPrescriptionResponse::class.java
            )
        )
        if (prescription != null && prescriptionId != null) {
            prescriptionResponse.prescription?.detail =
                examPrescriptionDetailRepository.findPrescriptionConclusions(prescriptionId)
        }

        return prescriptionResponse
    }

    fun saveConclusion(examId: Long, examConclusionRequest: ExamConclusionRequest): ExamConclusionEntity {
        val examConclusion =
            objectMapper.convertValue(examConclusionRequest, ExamConclusionEntity::class.java) as ExamConclusionEntity
        examConclusion.examId = examId
        examConclusion.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examConclusionRequest.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.DEFINITIVE, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamId(examId)
        examIcdRepository.saveAll(icds)

        savePrescriptionByExamId(examId, examConclusionRequest.prescription)

        return examConclusionRepository.save(examConclusion)
    }

    fun getPrescriptionByExamId(examId: Long): ConclusionPrescriptionResponse? {
        val prescriptionId =
            examPrescriptionRepository.findIdByExamIdAndPharmaType(
                examId,
                FixedCategoryCode.PHARMA_TYPE_MEDICINE_CODE.code
            )
        val prescription =
            if (prescriptionId == null) null else examPrescriptionRepository.findById(prescriptionId).orElse(null)

        var conclusionPrescription: ConclusionPrescriptionResponse? = null
        if (prescription != null) {
            conclusionPrescription =
                objectMapper.convertValue(prescription, ConclusionPrescriptionResponse::class.java)
            conclusionPrescription.detail =
                examPrescriptionDetailRepository.findPrescriptionConclusions(conclusionPrescription.id!!)
        }
        return conclusionPrescription
    }

    fun savePrescriptionByExamId(
        examId: Long,
        conclusionPrescription: ExamPrescriptionRequest?
    ) {
        val prescriptionId =
            examPrescriptionRepository.findIdByExamIdAndPharmaType(
                examId,
                FixedCategoryCode.PHARMA_TYPE_MEDICINE_CODE.code
            )
        var prescription =
            if (prescriptionId == null) null else examPrescriptionRepository.findById(prescriptionId).orElse(null)

        if (conclusionPrescription == null) {
            if (prescription != null) {
                examPrescriptionRepository.delete(prescription)
                val prescriptionDetails = getPrescriptionDetails(prescription.id!!)
                examPrescriptionDetailRepository.deleteAll(prescriptionDetails.map {
                    ExamPrescriptionDetailEntity(it.getId())
                })
            }
            return
        }

        if (prescription == null || prescription.status == ExamPrescriptionStatus.PENDING) {
            prescription =
                ExamPrescriptionEntity(
                    conclusionPrescription,
                    prescription?.id,
                    examId,
                    prescription?.code ?: generatePrescriptionCode()
                )

            prescription = examPrescriptionRepository.save(prescription)

            val prescriptionDetails = getPrescriptionDetails(prescription.id!!)
            examPrescriptionDetailRepository.deleteAll(prescriptionDetails.map {
                ExamPrescriptionDetailEntity(it.getId())
            })

            if (conclusionPrescription.detail != null) {
                examPrescriptionDetailRepository.saveAll(conclusionPrescription.detail!!.map {
                    ExamPrescriptionDetailEntity(it, examId, prescription.id)
                })
            }

        }
    }

    fun getPrescriptionDetails(prescriptionId: Long) =
        examPrescriptionDetailRepository.findPrescriptionConclusions(prescriptionId)

    fun generatePrescriptionCode(): String {
        val now = LocalDate.now()
        val fixCode = "DT"
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = seqGenerateTableService.getByTableExamPrescription()
        val current = seq.currentSeq.toString().padStart(5, '0')
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$fixCode.$dateCode.$current"
    }
}