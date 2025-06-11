package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterDTO
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterDetailResponse
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository

@Service
@Transactional
class RegisterServiceService(
    private val modelMapper: ModelMapper,
    private val registerServiceRepository: RegisterServiceRepository
) {
    fun save(registerServiceEntity: RegisterServiceEntity): RegisterServiceEntity {
        return registerServiceRepository.save(registerServiceEntity)
    }

    fun savePrescribedService(
        registerDTO: RegisterDTO,
        patient: PatientEntity,
        register: RegisterEntity
    ): RegisterServiceEntity {
        val registerServiceEntity =
            RegisterServiceEntity().apply {
                registerDTO.moreInfo?.let {
                    serviceId = it.serviceId!!
                    deptService = it.deptServiceId
                    patientId = patient.id!!
                    registerId = register.id!!
                    regNum = register.code!!
                    typePriceId = register.registerType!!
                    quantity = 1

                    //TODO: get user logged in
//        registerServiceEntity.deptOrder = id user logged in
                }
            }

        return registerServiceRepository.save(registerServiceEntity)
    }

    fun savePrescribedServices(
        registerId: Long, examId: Long, prescribedServices: List<PrescribedService>
    ): List<RegisterServiceEntity> {
        val savedRegisterServices =
            registerServiceRepository.findByRegisterIdAndExamIdAndIsDeletedFalse(registerId, examId)
        savedRegisterServices.forEach {
            it.isDeleted = true
        }
        registerServiceRepository.saveAll(savedRegisterServices)

        val registerServices = prescribedServices.map {
            RegisterServiceEntity().apply {
                modelMapper.map(it, this)
            }
        }

        return registerServiceRepository.saveAll(registerServices)
    }

    fun getPrescribedServices(registerId: Long, examId: Long) =
        registerServiceRepository.findByRegisterIdAndExamId(registerId, examId)

    fun findById(id: Long): RegisterServiceEntity? {
        return registerServiceRepository.findById(id).orElseThrow()
    }

    fun updateLstRegisterService(
        lstRegisterService: List<RegisterServiceEntity>
    ): List<RegisterServiceEntity> {
        return lstRegisterService.mapNotNull { input ->
            input.id?.let { id ->
                registerServiceRepository.findById(id).orElse(null)?.apply {
                    modelMapper.map(input, this)
                }
            }
        }.let {
            registerServiceRepository.saveAll(it)
        }
    }

}