package vn.vietlife.outpatientservice.business.examination.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ExamPrescriptionType
import vn.vietlife.outpatientservice.business.examination.dto.request.ExamPrescriptionConsumableRequest
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamConsumableResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.outpatientservice.business.examination.exception.ExamPrescriptionDetailNotFoundException
import vn.vietlife.outpatientservice.business.examination.exception.ExamPrescriptionNotFoundException
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.PharmaClient
import vn.vietlife.utils.feign.dto.request.PlusStockQuantityFeignRequest
import vn.vietlife.utils.feign.dto.request.StorageBatchUsed
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
class ExamConsumableService(
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val objectMapper: ObjectMapper,
    private val pharmaClient: PharmaClient,
    private val requestUtils: RequestUtils,
) {
    fun findByExam(examId: UUID, pageable: Pageable): ExamConsumableResponse? {
        val prescription =
            examPrescriptionRepository.findByExamIdAndType(examId, ExamPrescriptionType.CONSUMABLE) ?: return null

        val prescriptionResponse: ExamConsumableResponse = objectMapper.convertValue(
            prescription,
            ExamConsumableResponse::class.java
        )
        if (prescription.id != null) {
            prescriptionResponse.detail =
                examPrescriptionDetailRepository.findPrescriptionConsumables(prescription.id!!, pageable)
        }

        return prescriptionResponse
    }

    @Transactional
    fun saveExamPrescriptionConsumable(examId: UUID, consumableRequest: List<ExamPrescriptionConsumableRequest>) {
        if (consumableRequest.isEmpty()) {
            return
        }
        var prescription = examPrescriptionRepository.findByExamIdAndType(examId, ExamPrescriptionType.CONSUMABLE)

        if (prescription == null) {
            val examPrescription = ExamPrescriptionEntity(
                consumableRequest[0],
                examId,
                generatePrescriptionCode()
            )
            examPrescription.type = ExamPrescriptionType.CONSUMABLE
            examPrescription.doctorId = requestUtils.getEmployeeId()
            prescription = examPrescriptionRepository.save(examPrescription)
        }

        val examPrescriptionDetails = consumableRequest.map {
            ExamPrescriptionDetailEntity(
                it,
                prescription.examId,
                prescription.id
            )

        }.toList()

        pharmaClient.removeUsedBatch(consumableRequest.map {
            StorageBatchUsed(
                it.storageStockQuantityId!!,
                it.totalQty!!.toDouble()
            )
        })

        examPrescriptionDetailRepository.saveAll(examPrescriptionDetails)
    }

    fun deleteExamPrescriptionConsumable(examId: UUID, consumableDetailId: UUID) {
        val examPrescription = examPrescriptionRepository.findByExamIdAndType(examId, ExamPrescriptionType.CONSUMABLE)
            ?: throw ExamPrescriptionNotFoundException("examPrescriptionNotFound", "Không tìm thấy phiếu kê VTTH")

        val examPrescriptionConsumable = examPrescriptionDetailRepository.findById(consumableDetailId).orElseThrow {
            ExamPrescriptionDetailNotFoundException("examPrescriptionDetailNotFound", "Không tìm thấy thông tin vật tư đã kê")
        }

        if (examPrescription.storageId != null && examPrescriptionConsumable.itemId != null && examPrescriptionConsumable.batchNumber != null &&
            examPrescriptionConsumable.docRef != null && examPrescriptionConsumable.totalQty != null
        ) {
            pharmaClient.plusStockQuantity(
                PlusStockQuantityFeignRequest(
                    examPrescription.storageId!!,
                    examPrescriptionConsumable.itemId!!,
                    examPrescriptionConsumable.batchNumber!!,
                    examPrescriptionConsumable.docRef!!,
                    examPrescriptionConsumable.totalQty!!.toDouble()
                )
            )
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