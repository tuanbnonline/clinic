package vn.vietlife.outpatientservice.business.examination.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.ExamNursingStatus
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingDetailResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingPrescriptionResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.ExamNursingResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.RegisterExamPatient
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingDetailEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingEntity
import vn.vietlife.outpatientservice.business.examination.entity.ExamNursingPrescriptionEntity
import vn.vietlife.outpatientservice.business.examination.exception.ExamNursingNotFoundException
import vn.vietlife.outpatientservice.business.examination.repository.ExamNursingDetailRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamNursingPrescriptionRepository
import vn.vietlife.outpatientservice.business.examination.repository.ExamNursingRepository
import vn.vietlife.utils.feign.common.AdminClient
import java.util.*

@Service
class ExamNursingService(
    val examNursingRepository: ExamNursingRepository,
    val examNursingDetailRepository: ExamNursingDetailRepository,
    val examNursingPrescriptionRepository: ExamNursingPrescriptionRepository,
    val modelMapper: ModelMapper,
    val adminClient: AdminClient
) {
    fun getExamNursing(examId: UUID): ExamNursingResponse? {
        val nursing = examNursingRepository.findByExamId(examId)
        return getNursing(nursing)
    }

    fun getNursing(nursing: ExamNursingEntity?): ExamNursingResponse? {
        if (nursing != null) {
            val nursingResponse = modelMapper.map(nursing, ExamNursingResponse::class.java)
            val detail = examNursingDetailRepository.findByExamNursingId(nursing.id!!)
            if (detail.isNotEmpty()) {
                val detailResponses = ArrayList<ExamNursingDetailResponse>()
                detail.forEach {
                    val detailResponse = modelMapper.map(it, ExamNursingDetailResponse::class.java)

                    val prescription = examNursingPrescriptionRepository.findByExamNursingDetailIdWithPharma(it.id!!)
                    if (prescription.isNotEmpty()) {
                        detailResponse.prescription = prescription.map { pre ->
                            modelMapper.map(
                                pre,
                                ExamNursingPrescriptionResponse::class.java
                            )
                        }
                    }
                    detailResponses.add(detailResponse)
                }
                nursingResponse.detail = detailResponses
            }

            return nursingResponse
        }
        return null
    }

    fun getNursingDetail(nursingId: UUID) = examNursingDetailRepository.findByExamNursingId(nursingId)

    fun getNursingPrescription(detailId: UUID) = examNursingPrescriptionRepository.findByExamNursingDetailId(detailId)

    fun saveNursing(registerId: UUID, examId: UUID, examNursing: ExamNursingResponse) {
        val savedNursing = examNursingRepository.findByExamId(examId)
        var nursing = ExamNursingEntity(registerId, examId, examNursing)
        var details = listOf<ExamNursingDetailEntity>()
        if (savedNursing != null && savedNursing.id != null) {
            details = getNursingDetail(savedNursing.id!!)

            nursing.id = savedNursing.id
            nursing.status = if (details.isEmpty()) {
                ExamNursingStatus.NOT_CARED
            } else {
                ExamNursingStatus.IN_PROGRESS
            }
        } else {
            nursing.status = ExamNursingStatus.NOT_CARED
        }
        nursing = examNursingRepository.save(nursing)

        details.forEach {
            examNursingPrescriptionRepository.deleteAll(getNursingPrescription(it.id!!))
        }
        examNursingDetailRepository.deleteAll(details)

        examNursing.detail.map detail@{
            var detail = modelMapper.map(it, ExamNursingDetailEntity::class.java)
            detail.examNursingId = nursing.id
            detail = examNursingDetailRepository.save(detail)

            val prescriptionEntities = it.prescription.map prescription@{
                val prescription = modelMapper.map(it, ExamNursingPrescriptionEntity::class.java)
                prescription.examNursingDetailId = detail.id
                return@prescription prescription
            }

            examNursingPrescriptionRepository.saveAll(prescriptionEntities)

            return@detail detail
        }
    }

    fun completeNursing(registerId: UUID, examId: UUID, examNursingId: UUID) {
        val examNursing = examNursingRepository.findByRegisterIdAndExamIdAndId(registerId, examId, examNursingId)
            ?: throw ExamNursingNotFoundException("notFound", "Không tìm thấy phiếu điều dưỡng khám")
        examNursing.status = ExamNursingStatus.COMPLETED
        examNursingRepository.save(examNursing)
    }

    fun getNursing(examNursingId: UUID): ExamNursingResponse? {
        val nursing = examNursingRepository.findById(examNursingId).orElseThrow {
            ExamNursingNotFoundException("notFound", "Không tìm thấy phiếu điều dưỡng khám")
        }
        return getNursing(nursing)
    }

    fun getRegisterExamPatientByNursing(nursingId: UUID): RegisterExamPatient? {
        val registerExamPatient = examNursingRepository.findRegisterExamPatientByNursing(nursingId)

        if (registerExamPatient.patientGenderId != null) {
            val genderResponse =
                adminClient.getCategoryById(CategoryGroupCode.CATEGORY.code, registerExamPatient.patientGenderId)
            if (genderResponse.data != null) {
                registerExamPatient.patientGender = genderResponse.data!!.name
            }
        }

        return registerExamPatient
    }
}