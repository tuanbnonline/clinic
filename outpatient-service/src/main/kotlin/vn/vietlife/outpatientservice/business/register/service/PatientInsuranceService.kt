package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.entity.PatientInsuranceEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.repository.PatientInsuranceRepository
import java.util.*

@Service
@Transactional
class PatientInsuranceService(
    private val patientInsuranceRepository: PatientInsuranceRepository,
) {

    fun saveFromRegister(dto: RegisterRequest, register: RegisterEntity) {
        if (dto.registerInfo?.isInsurance != true) return
        val request = dto.registerInfo?.insuranceInfo ?: return
//        if (request.expiredDate != null && request.expiredDate!!.isBefore(LocalDate.now())) throw PatientInsuranceException(
//            "invalidExpiredDate",
//            "Ngày hết hạn không được trước ngày hiện tại"
//        )

        val ins = getByRegisterId(register.id!!)
        if (ins == null) {
            patientInsuranceRepository.save(
                request.toPatientInsurance().apply {
                    registerDate = register.registerDate
                    patientId = register.patientId
                    registerId = register.id
                }
            )
        } else {
            ins.apply {
                registerId = register.id
                brand = request.brand
                number = request.number
                expiredDate = request.expiredDate
                coverageLimit = request.coverageLimit
                registerDate = register.registerDate
                patientId = register.patientId
                registerId = register.id
            }
            patientInsuranceRepository.save(ins)
        }
    }

    fun getByRegisterId(registerId: UUID): PatientInsuranceEntity? {
        return patientInsuranceRepository.findFirstByRegisterId(registerId)
    }

    fun getInsuranceByPatientId(patientId: UUID): List<PatientInsuranceEntity> {
        return patientInsuranceRepository.findAllByPatientIdOrderByCreatedAtDesc(patientId)
    }

    fun updatePaidByPatientIdAndRegisterId(patientId: UUID?, registerId: UUID?) {
        val patientInsurance = patientInsuranceRepository.findByPatientIdAndRegisterId(patientId, registerId)
        patientInsurance?.apply {
            paid = !patientInsurance.paid!!
        }
        patientInsurance?.let { patientInsuranceRepository.save(it) }
    }


}