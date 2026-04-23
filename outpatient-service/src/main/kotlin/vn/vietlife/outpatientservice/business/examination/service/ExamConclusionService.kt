package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.core.constant.outpatient.ExamIcdType
import vn.vietlife.core.constant.outpatient.ExaminationStatus
import vn.vietlife.outpatientservice.business.examination.dto.ExamConclusionPayload
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamConclusionRequest
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ConclusionPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConclusionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamIcdResponse
import vn.vietlife.outpatientservice.business.examination.dto.toResponse
import vn.vietlife.outpatientservice.business.examination.entity.*
import vn.vietlife.outpatientservice.business.examination.repository.ExamConclusionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamIcdRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.medicaldocument.service.MedicalDocumentService
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.pharma.AddNewPharmaFromPresRequest
import vn.vietlife.utils.feign.dto.request.pharma.DeletePharmaFromPres
import vn.vietlife.utils.feign.dto.request.pharma.DeletePharmaFromPresRequest
import vn.vietlife.utils.feign.dto.response.ExamResponse
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class ExamConclusionService(
    private val examService: ExamService,
    private val patientService: PatientService,
    private val examConclusionRepository: ExamConclusionRepository,
    private val examIcdRepository: ExamIcdRepository,
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
    private val medicalDocumentService: MedicalDocumentService,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val objectMapper: ObjectMapper,
    private val pharmaClient: PharmaClient,
    private val requestUtils: RequestUtils
) {
    fun findByExam(examId: UUID): ExamConclusionResponse? {
        val examConclusion = examConclusionRepository.findByExamId(examId) ?: return null
        val idcs = examIcdRepository.findByExamIdAndType(examId, ExamIcdType.DEFINITIVE)
        val conclusion = ExamConclusionPayload(examConclusion, idcs.map { ExamIcdResponse(it) })

        val prescription = examPrescriptionRepository.findByExamIdAndType(examId, ExamPrescriptionType.MEDICINE)
        val prescriptionResponse: ExamConclusionResponse = conclusion.toResponse(
            objectMapper.convertValue(
                prescription,
                ConclusionPrescriptionResponse::class.java
            )
        )
        if (prescription?.id != null) {
            prescriptionResponse.prescription?.details =
                examPrescriptionDetailRepository.findPrescriptionConclusions(prescription.id!!)
        }

        return prescriptionResponse
    }

    @Transactional
    fun saveConclusion(examId: UUID, examConclusionRequest: ExamConclusionRequest): ExamConclusionEntity {
        val exam = examService.findById(examId)
        exam.examStatus = ExaminationStatus.CONCLUDED

        var examConclusion =
            objectMapper.convertValue(examConclusionRequest, ExamConclusionEntity::class.java) as ExamConclusionEntity
        examConclusion.examId = examId
        examConclusion.id = findByExam(examId)?.id

        val icds: List<ExamIcdEntity> = examConclusionRequest.icds?.map { icd ->
            ExamIcdEntity(null, examId, ExamIcdType.DEFINITIVE, icd.isPrimary, icd.icdId, icd.icdCode, icd.icdContent)
        } ?: ArrayList()
        examIcdRepository.deleteByExamIdAndType(examId, ExamIcdType.DEFINITIVE)
        examIcdRepository.saveAll(icds)

        savePrescriptionByExam(exam, examConclusionRequest.prescription)

        examConclusion = examConclusionRepository.save(examConclusion)

        medicalDocumentService.saveMedicalDocument(exam.registerId!!, exam.patientId!!)

        return examConclusion
    }

    fun getPrescriptionByExamId(examId: UUID): ConclusionPrescriptionResponse? {
        val prescription = examPrescriptionRepository.findByExamIdAndType(examId, ExamPrescriptionType.MEDICINE)

        var conclusionPrescription: ConclusionPrescriptionResponse? = null
        if (prescription != null) {
            conclusionPrescription =
                objectMapper.convertValue(prescription, ConclusionPrescriptionResponse::class.java)
            conclusionPrescription.details =
                examPrescriptionDetailRepository.findPrescriptionConclusions(conclusionPrescription.id!!)
        }
        return conclusionPrescription
    }

    fun savePrescriptionByExam(
        exam: ExamEntity,
        conclusionPrescription: ExamPrescriptionRequest?,
    ) {
        val examId = exam.id!!
        val patient = patientService.findById(exam.patientId!!)

        var prescription = examPrescriptionRepository.findByExamIdAndType(examId, ExamPrescriptionType.MEDICINE)

        if (conclusionPrescription == null) {
            if (prescription != null) {
                examPrescriptionRepository.delete(prescription)
                val prescriptionDetails = getPrescriptionDetails(prescription.id!!)
                examPrescriptionDetailRepository.deleteAll(prescriptionDetails.map {
                    ExamPrescriptionDetailEntity(it.id)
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
            prescription.type = ExamPrescriptionType.MEDICINE
            prescription.doctorId = requestUtils.getEmployeeId()
            prescription = examPrescriptionRepository.save(prescription)

            val prescriptionDetails = getPrescriptionDetails(prescription.id!!)
            examPrescriptionDetailRepository.deleteAll(prescriptionDetails.map {
                ExamPrescriptionDetailEntity(it.id)
            })

            val storageId = prescription.storageId!!

            var detail = listOf<ExamPrescriptionDetailEntity>()
            if (conclusionPrescription.detail != null) {
                detail = examPrescriptionDetailRepository.saveAll(conclusionPrescription.detail!!.map {
                    ExamPrescriptionDetailEntity(it, examId, prescription.id)
                })
            }

            val mapDetail = conclusionPrescription.detail!!.associateBy { it.tempKey() }

            //TODO: hiện tại xóa 1, thêm 1 => xóa nhiều, thêm nhiều
            try {
                prescriptionDetails.forEach {
                    pharmaClient.deletePharmaFromPres(
                        DeletePharmaFromPresRequest(
                            pharma = DeletePharmaFromPres(
                                pharmaId = it.itemId!!,
                                storageId = storageId,
                                quantity = (it.totalQty ?: 0).toDouble(),
                                batchNumber = it.batchNumber!!,
                                presDetailId = it.id!!,
                            ), presId = prescription.id!!
                        )
                    )
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }

            try {
                pharmaClient.addNewPharmaToPres(
                    AddNewPharmaFromPresRequest(
                        exam = objectMapper.convertValue(exam, ExamResponse::class.java),
                        presId = prescription.id!!,
                        storageId = storageId,
                        distributedPharma = detail.map {
                            it.toAddNewPharmaToPres(
                                storageId = storageId,
                                mapDetail["${it.itemId}_${it.batchNumber}_${it.totalQty}"]
                            )
                        },
                        patient = objectMapper.convertValue(patient, PatientFeignResponse::class.java),
                    ),
                )
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    fun getPrescriptionDetails(prescriptionId: UUID) =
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