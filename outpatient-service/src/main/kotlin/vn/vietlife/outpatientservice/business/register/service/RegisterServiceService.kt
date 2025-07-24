package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenService
import vn.vietlife.outpatientservice.business.cls.ClsSpecimenTestService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeader
import vn.vietlife.outpatientservice.business.cls.entity.ClsSpecimen
import vn.vietlife.outpatientservice.business.cls.entity.ClsSpecimenTest
import vn.vietlife.outpatientservice.business.cls.entity.SpecimenStatus
import vn.vietlife.outpatientservice.business.cls.entity.SpecimenTestStatus
import vn.vietlife.outpatientservice.business.event.ClsPrescribedService
import vn.vietlife.outpatientservice.business.event.CytologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.OutPatientServiceEventPublisher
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
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity.RegisterOrderStatus
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.register.exception.RegisterServiceOperationException
import vn.vietlife.outpatientservice.business.register.repository.RegisterRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.dto.request.CommonSearchModel
import vn.vietlife.utils.feign.dto.response.ServiceFeignResponse
import vn.vietlife.utils.feign.dto.response.ServiceGroupResponse
import java.time.LocalDateTime

@Service
@Transactional
class RegisterServiceService(
    private val i18n: I18n,
    private val modelMapper: ModelMapper,
    val eventPublisher: OutPatientServiceEventPublisher,
    private val registerServiceRepository: RegisterServiceRepository,
    private val registerRepository: RegisterRepository,
    private val registerOrderService: RegisterOrderService,
    private val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    private val clsSpecimenService: ClsSpecimenService,
    private val clsSpecimenTestService: ClsSpecimenTestService,
    private val adminClient: AdminClient,
    private val requestUtils: RequestUtils,
) {
    fun save(registerServiceEntity: RegisterServiceEntity): RegisterServiceEntity {
        return registerServiceRepository.save(registerServiceEntity)
    }

    fun saveAll(registerServices: List<RegisterServiceEntity>): List<RegisterServiceEntity> {
        return registerServiceRepository.saveAll(registerServices)
    }

    fun saveToRegisterOrder(
        registerRequest: RegisterRequest, patient: PatientEntity, register: RegisterEntity
    ): RegisterOrderEntity? {
        return if (registerRequest.moreInfo?.serviceId != null) {
            val service = adminClient.getServiceByIdDetail(registerRequest.moreInfo!!.serviceId!!).run {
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
                        service?.serviceGroupCode ?: "", register
                    ),
                    serviceTypeId = service?.serviceTypeId,
                    serviceGroupId = service?.serviceGroupId,
                    deptOrder = registerRequest.moreInfo?.deptServiceId,
                    userOrder = registerRequest.moreInfo?.deptServiceId,
                    status = RegisterOrderEntity.RegisterOrderStatus.NEW
                )
            )
        } else null

    }


    //Tiep nhan
    fun savePrescribedService(
        registerRequest: RegisterRequest, patient: PatientEntity, register: RegisterEntity
    ): RegisterServiceEntity {
        val registerOrder = saveToRegisterOrder(
            registerRequest, patient, register
        )

        val registerServiceEntity = RegisterServiceEntity().apply {
            registerRequest.moreInfo?.let {
                serviceId = it.serviceId!!
                deptService = it.deptServiceId
                patientId = patient.id!!
                registerId = register.id!!
                regNum = register.code!!
                typePriceId = register.registerType!!
                quantity = 1
                registerOrderId = registerOrder?.id
                registerOrderNumber = registerOrder?.registerOrderNumber
                if (registerRequest.moreInfo?.noFees == true) {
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

        return savePrescribedServices(register.id!!, null, mutableListOf(registerServiceEntity)).first()
    }

    //Chi Dinh Kham Benh
    @Transactional
    fun savePrescribedServices(
        registerId: Long, examId: Long, prescribedServices: List<PrescribedService>
    ): List<RegisterServiceEntity> {
        val prescribedServiceEntities = prescribedServices.map { prescribedService ->
            RegisterServiceEntity().apply {
                modelMapper.map(prescribedService, this)
                status = RegisterServiceEntity.RegisterServiceStatus.PENDING_EXECUTION
            }
        }
        return savePrescribedServices(registerId, examId, prescribedServiceEntities)
    }

    //Chi Dinh Le
    fun savePrescribedServices(
        registerId: Long, prescribedServices: List<PrescribedService>
    ): List<RegisterServiceEntity> {
        val prescribedServiceEntities = prescribedServices.map { prescribedService ->
            RegisterServiceEntity().apply {
                modelMapper.map(prescribedService, this)
                status = RegisterServiceEntity.RegisterServiceStatus.PENDING_EXECUTION
            }
        }
        return savePrescribedServices(registerId, null, prescribedServiceEntities)
    }

    fun getPrescribedServices(registerId: Long, examId: Long) =
        registerServiceRepository.findByRegisterIdAndExamId(registerId, examId)

    fun getPrescribedServices(registerId: Long) = registerServiceRepository.findByRegisterId(registerId)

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
        request: RegisterServiceCoordinationRequest, pageable: Pageable
    ): List<RegisterServiceCoordination> {
        return registerServiceRepository.getLstRSCoordination(request, pageable)
    }

    fun statisticsRegisterService(
        request: RegisterServiceCoordinationRequest, pageable: Pageable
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

    //LIEN KET CLS & LIS
    fun savePrescribedServices(
        registerId: Long, examId: Long?, prescribedServices: List<RegisterServiceEntity>
    ): List<RegisterServiceEntity> {
        //TODO: check lại, không xóa hết vì có thể còn có dịch vụ ban đầu
        if (examId != null) {
            registerOrderService.softDeleteAllByRegisterIdAndExamId(registerId, examId)
            registerServiceRepository.softDeleteAllByRegisterIdAndExamId(registerId, examId)
        } else {
            registerOrderService.softDeleteAllByRegisterId(registerId)
            registerServiceRepository.softDeleteAllByRegisterId(registerId)
        }

        if (prescribedServices.isEmpty()) return emptyList()

        val register = registerRepository.findById(registerId)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }

        val serviceIds = prescribedServices.map { prescribedService -> prescribedService.serviceId!! }

        val services = adminClient.getAllServiceDetailByIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data else throw RegisterServiceOperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }
        val serviceMap = services!!.associateBy(ServiceFeignResponse::id)

        val prescribedServiceGroupMap = prescribedServices.groupBy { it.serviceGroupId }

        var registerOrders = prescribedServiceGroupMap.keys.map { serviceGroupId ->
            val prescribedService = prescribedServiceGroupMap[serviceGroupId]!!.first()
            RegisterOrderEntity().apply {
                modelMapper.map(prescribedService, this)
                siteId = requestUtils.getSiteId()
                regNum = register.code
                patientId = register.patientId
                this@apply.registerId = register.id
                this@apply.examId = examId
                registerOrderNumber = registerOrderService.generateServiceDocNum(
                    serviceMap[prescribedService.serviceId]!!.serviceGroupCode ?: "", register
                )
                serviceTypeId = prescribedService.serviceTypeId
                this@apply.serviceGroupId = serviceGroupId
                deptOrder = prescribedService.deptOrder
                userOrder = prescribedService.userOrder
                status = RegisterOrderStatus.NEW
            }
        }
        registerOrders = registerOrderService.saveAll(registerOrders)

        val registerOrderByServiceGroupMap = registerOrders.associateBy(RegisterOrderEntity::serviceGroupId)

        var registerServices = prescribedServices.map {
            RegisterServiceEntity().apply {
                modelMapper.map(it, this)
                registerOrderId = registerOrderByServiceGroupMap[it.serviceGroupId]!!.id
                registerOrderNumber = registerOrderByServiceGroupMap[it.serviceGroupId]!!.registerOrderNumber
                orderType = RegisterServiceEntity.OrderType.BY_REGISTER
            }
        }

        registerServices = registerServiceRepository.saveAll(registerServices)

        //Cytology
        val serviceGroup =
            adminClient.searchCommon<ServiceGroupResponse>("SERVICE_GROUP", CommonSearchModel(code = "XNTBH")).run {
                if (status == HttpStatus.OK.value()) this.data.content.firstOrNull() else throw RegisterServiceOperationException(
                    code = "notFound",
                    message = i18n.getMessage("registerService.notFound")
                )
            }
        if (serviceGroup == null)
            throw RegisterServiceOperationException(code = "serviceGroup", "serviceGroup")

        val gynPrescribedServices = registerServices.filter { it.serviceGroupId != serviceGroup.id }
        if (gynPrescribedServices.isNotEmpty()) {
            val prescribedServiceEvents = gynPrescribedServices.map {
                ClsPrescribedService().apply {
                    modelMapper.map(it, this@apply)
                }
            }
            eventPublisher.publishGynServicePrescribedEvent(prescribedServiceEvents)
        }


        //CLS

        val clsPrescribedServices = registerServices.filter {
            serviceMap[it.serviceId]!!.isLis == true
        }

        if (clsPrescribedServices.isEmpty())
            return registerServices

        val clsPrescribedServiceGroupMap = clsPrescribedServices.groupBy { it.serviceGroupId }


        val clsServiceResultHeaders = clsPrescribedServiceGroupMap.keys.map {
            val registerOrder = registerOrderByServiceGroupMap[it]!!
            ClsServiceResultHeader().apply {
                this@apply.serviceGroupId = registerOrder.serviceGroupId
                registerOrderId = registerOrder.id
                registerOrderNumber = registerOrder.registerOrderNumber
                deptOrder = registerOrder.deptOrder
            }
        }
        clsServiceResultHeaderService.saveAll(clsServiceResultHeaders)


        val clsServiceIds = clsPrescribedServices.map { it.serviceId!! }
        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(clsServiceIds).run {
            if (status == HttpStatus.OK.value()) this.data else throw RegisterServiceOperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }
        val serviceParameterMap = serviceParameters!!.groupBy { it.serviceId }

        val clsSpecimens = mutableListOf<ClsSpecimen>()
        val clsSpecimenTests = mutableListOf<ClsSpecimenTest>()
        clsPrescribedServiceGroupMap.forEach { entry ->
            val registerOrder = registerOrderByServiceGroupMap[entry.key]!!
            val sid = clsSpecimenService.getNextSid()
            val slsSpecimen = ClsSpecimen().apply {
                this.sid = sid
                registerOrderId = registerOrder.id
                patientId = registerOrder.patientId
                this.registerId = registerOrder.registerId
                sampleType = entry.key
                status = SpecimenStatus.NEW
                orderAt = LocalDateTime.now()
                //TODO:orderBy Miss
            }
            clsSpecimens.add(slsSpecimen)

            //1 service co nhieu chi tieu chi tiet
            entry.value.forEach { registerService ->
                val sParameterByServiceId = serviceParameterMap[registerService.serviceId]!!
                sParameterByServiceId.forEach { sParameters ->
                    val clsSpecimenTest = ClsSpecimenTest().apply {
                        this.sid = sid
                        serviceId = sParameters.serviceId
                        serviceCode = sParameters.serviceCode
                        parameterId = sParameters.id
                        parameterCode = sParameters.parameterCode
                        status = SpecimenTestStatus.DRAFT
                    }
                    clsSpecimenTests.add(clsSpecimenTest)
                }

            }

        }
        clsSpecimenService.saveAll(clsSpecimens)
        clsSpecimenTestService.saveAll(clsSpecimenTests)



        return registerServices
    }
}