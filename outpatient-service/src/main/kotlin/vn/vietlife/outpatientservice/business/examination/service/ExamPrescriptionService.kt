package vn.vietlife.outpatientservice.business.examination.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ExamPrescriptionStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.ConclusionPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamPrescriptionsDetailResponse
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamPrescriptionEntity
import vn.vietlife.outpatientservice.business.examination.exception.ExamPrescriptionException
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamPrescriptionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionFeignRequest
import java.time.LocalDateTime
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Service
@Transactional
class ExamPrescriptionService(
    private val examPrescriptionRepository: ExamPrescriptionRepository,
    private val examPrescriptionDetailRepository: ExamPrescriptionDetailRepository,
    private val examConclusionService: ExamConclusionService,
    private val modelMapper: ModelMapper,
    private val examRepository: ExamRepository,
) {

    fun searchDetail(patientId: UUID, storageId: UUID): ExamPrescriptionResponse {
        val rs = ExamPrescriptionResponse(
            patientId = patientId,
        )
        rs.prescriptions.addAll(examPrescriptionRepository.getPrescriptionNotRelease(patientId, storageId).map {
            ExamPrescriptionsDetailResponse(
                id = it.getPrescriptionId(),
                details = examPrescriptionDetailRepository.findPrescriptionConclusions(it.getPrescriptionId()!!)
            )
        })

        return rs
    }

    fun createExamPresByRegisterService(request: ExamPrescriptionFeignRequest): ExamPrescriptionEntity {
        val entity = ExamPrescriptionEntity(
            examId = request.examId,
            code = examConclusionService.generatePrescriptionCode(),
            doctorId = request.doctorId,
            type = request.type,
            storageId = request.storageId,
            note = request.note,
            status = request.status,
            prescriptionDate = LocalDateTime.now(),

            )
        examPrescriptionRepository.save(entity)
        val items = request.items.map {
            ExamPrescriptionDetailEntity(
                examId = entity.examId,
                prescriptionId = entity.id,
                priceType = it.priceType,
                itemId = it.itemId,
//                frequencyQuantity = it.frequencyQuantity,
//                dosageFrequencyId = it.dosageFrequencyId,
//                qtyPerDosage = it.qtyPerDosage,
                unitUse = it.unitUse,
                unitSell = it.unitSell,
                duringDay = it.duringDay,
                totalQty = it.totalQty,
                routeId = it.routeId,
                guideUseText = it.guideUseText,
                note = it.note,
                batchNumber = it.batchNumber,
                expireDate = it.expireDate,
                price = it.price,
                totalAmount = it.totalAmount,
                isFree = it.isFree,
                docRef = it.docRef,
            )
        }
        examPrescriptionDetailRepository.saveAll(items)
        return entity
    }

    fun cancelExamPrescription(examPrescriptionIds: List<UUID>): List<ExamPrescriptionEntity> {
        if (examPrescriptionIds.isEmpty()) {
            return listOf()
        }

        val examPrescriptions = examPrescriptionRepository.findAllById(examPrescriptionIds)

        examPrescriptions.forEach { examPrescription ->
            if (examPrescription.status == ExamPrescriptionStatus.RELEASED) {
                throw ExamPrescriptionException(
                    "examPrescriptionReleased",
                    "Exam prescription ${examPrescription.code} has been released."
                )
            }

            examPrescription.status = ExamPrescriptionStatus.CANCELED
        }

        return examPrescriptionRepository.saveAll(examPrescriptions)
    }

    fun getDetailByCode(presCode: String): ConclusionPrescriptionResponse {
        val rs = ConclusionPrescriptionResponse()
        val pres = examPrescriptionRepository.findByCode(presCode).let {
            when (it.size) {
                1 -> it.first()
                0 -> throw ExamPrescriptionException("notFound", "Không tìm thấy đơn thuốc có mã $presCode")
                else -> throw ExamPrescriptionException(
                    "oneMorePresSameCode",
                    "Có nhiều hơn 1 đơn thuốc với mã $presCode"
                )
            }
        }
        val details = examPrescriptionDetailRepository.findPrescriptionConclusions(
            pres.id!!
        )
        val exam = examRepository.findById(pres.examId!!).getOrNull()
        modelMapper.map(pres, rs)
        exam?.let { modelMapper.map(it, rs.exam) }
        rs.details = details
        return rs
    }
}