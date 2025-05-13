package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterDTO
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

    fun findByCode(code: String) = registerServiceRepository.findByCode(code)

    fun saveRegisterService(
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

    fun saveRegisterService(
        prescribedServices: List<PrescribedService>
    ): List<RegisterServiceEntity> {
        val registerServices = prescribedServices.map {
            RegisterServiceEntity().apply {
                modelMapper.map(it, this)
            }
        }

        return registerServiceRepository.saveAll(registerServices)
    }
}