package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.constants.FeeStatus
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.RegisterServiceCoordinationRequest
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.RegisterServiceDeptRequest
import vn.vietlife.outpatientservice.business.register.dto.response.PatientWaitingServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.registerservice.RegisterServiceCoordination
import vn.vietlife.outpatientservice.business.register.dto.response.registerservice.RegisterServiceStatistics
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.feign.AdminClient

@Service
@Transactional
class RegisterServiceService(
    private val modelMapper: ModelMapper,
    private val registerServiceRepository: RegisterServiceRepository,
    private val registerOrderService: RegisterOrderService,
    private val adminClient: AdminClient,
) {
    fun save(registerServiceEntity: RegisterServiceEntity): RegisterServiceEntity {
        return registerServiceRepository.save(registerServiceEntity)
    }

    fun saveAll(registerServices: List<RegisterServiceEntity>): List<RegisterServiceEntity> {
        return registerServiceRepository.saveAll(registerServices)
    }

    fun saveToRegisterOrder(
        registerRequest: RegisterRequest,
        patient: PatientEntity,
        register: RegisterEntity
    ): RegisterOrderEntity? {
        return if (registerRequest.registerServiceInfo?.serviceId != null) {
            val service = adminClient.getServiceByIdDetail(registerRequest.registerServiceInfo!!.serviceId!!).run {
                if (status == HttpStatus.OK.value()) {
                    this.data
                } else {
                    null
                }
            }

            registerOrderService.save(
                RegisterOrderEntity(
                    regNum = register.code,
                    patientId = patient.id,
                    registerId = register.id,
                    registerOrderNumber = registerOrderService.generateServiceDocNum(
                        service?.serviceGroupCode ?: "",
                        register
                    ),
                    serviceTypeId = service?.serviceTypeId,
                    serviceGroupId = service?.serviceGroupId,
                    deptOrder = registerRequest.registerServiceInfo?.deptService,
                    userOrder = registerRequest.registerServiceInfo?.deptService,
                    status = RegisterOrderEntity.RegisterOrderStatus.CREATED
                )
            )
        } else null

    }


    fun savePrescribedService(
        registerRequest: RegisterRequest,
        patient: PatientEntity,
        register: RegisterEntity
    ): RegisterServiceEntity {
        val registerOrder = saveToRegisterOrder(
            registerRequest,
            patient,
            register
        )

        val registerServiceEntity =
            RegisterServiceEntity().apply {
                registerRequest.registerServiceInfo?.let {
                    serviceId = it.serviceId!!
                    deptService = it.deptService
                    patientId = patient.id!!
                    registerId = register.id!!
                    regNum = register.code!!
                    typePriceId = register.registerType!!
                    quantity = 1
                    registerOrderId = registerOrder?.id
                    registerOrderNumber = registerOrder?.registerOrderNumber
                    if (registerRequest.registerInfo?.noFees == true) {
                        status = RegisterServiceEntity.RegisterServiceStatus.PENDING_EXECUTION
                        feeStatus = FeeStatus.UNPAID
                    } else {
                        status = RegisterServiceEntity.RegisterServiceStatus.CREATED
                        feeStatus = FeeStatus.UNPAID
                    }
                    //TODO: get user logged in
//        registerServiceEntity.deptOrder = id user logged in
                }
            }

        return registerServiceRepository.save(registerServiceEntity)
    }

    fun savePrescribedServices(
        registerId: Long, examId: Long, prescribedServices: List<PrescribedService>
    ): List<RegisterServiceEntity> {

        //TODO: check lại, không xóa hết vì có thể còn có dịch vụ ban đầu
        val savedRegisterServices =
            registerServiceRepository.findByRegisterIdAndExamIdAndIsDeletedFalse(registerId, examId)
        savedRegisterServices.forEach {
            it.isDeleted = true
        }
        registerServiceRepository.saveAll(savedRegisterServices)

        val registerServices = prescribedServices.map {
            RegisterServiceEntity().apply {
                modelMapper.map(it, this)
                status = RegisterServiceEntity.RegisterServiceStatus.PENDING_EXECUTION
            }
        }

        return registerServiceRepository.saveAll(registerServices)
    }

    fun savePrescribedServices(
        registerId: Long, prescribedServices: List<PrescribedService>
    ): List<RegisterServiceEntity> {

        //TODO: check lại, không xóa hết vì có thể còn có dịch vụ ban đầu
        val savedRegisterServices =
            registerServiceRepository.findByRegisterIdAndIsDeletedFalse(registerId)
        savedRegisterServices.forEach {
            it.isDeleted = true
        }
        registerServiceRepository.saveAll(savedRegisterServices)

        val registerServices = prescribedServices.map {
            RegisterServiceEntity().apply {
                modelMapper.map(it, this)
                status = RegisterServiceEntity.RegisterServiceStatus.PENDING_EXECUTION
            }
        }

        return registerServiceRepository.saveAll(registerServices)
    }

    fun getPrescribedServices(registerId: Long, examId: Long) =
        registerServiceRepository.findByRegisterIdAndExamId(registerId, examId)

    fun getPrescribedServices(registerId: Long) =
        registerServiceRepository.findByRegisterId(registerId)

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

    fun findFirstByRegisterIdOrderByCreatedTime(registerId: Long): RegisterServiceEntity? {
        return registerServiceRepository.findFirstByRegisterIdOrderByCreatedAtDesc(registerId)
    }

    fun getWaitingPatientService(serviceId: Long): List<PatientWaitingServiceProjection> {
        return registerServiceRepository.findAllWaitingPatientService(serviceId)
    }

    fun isRegisterIsPaid(registerId: Long): Boolean {
        return registerServiceRepository.isRegisterIdPaid(registerId)
    }

    fun getLstRSCoordination(
        request: RegisterServiceCoordinationRequest,
        pageable: Pageable
    ): List<RegisterServiceCoordination> {
        return registerServiceRepository.getLstRSCoordination(request, pageable)
    }

    fun statisticsRegisterService(
        request: RegisterServiceCoordinationRequest,
        pageable: Pageable
    ): List<RegisterServiceStatistics> {
        return registerServiceRepository.statisticsRegisterService(request, pageable)
    }

    fun updateDeptService(request: RegisterServiceDeptRequest): Long {
        val ids = request.lstRegisterServiceId
        val newDeptId = request.deptNew
        if (ids.isEmpty()) return 0
        val registerServices = registerServiceRepository.findAllById(ids)
        registerServices.forEach { it.deptService = newDeptId }
        registerServiceRepository.saveAll(registerServices)

        return registerServices.size.toLong()
    }
}