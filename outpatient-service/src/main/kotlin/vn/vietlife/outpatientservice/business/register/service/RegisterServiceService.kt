package vn.vietlife.outpatientservice.business.register.service

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.outpatientservice.business.event.*
import vn.vietlife.outpatientservice.business.examination.service.ExamService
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
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.LisClient
import vn.vietlife.utils.feign.dto.response.ServiceFeignResponse
import vn.vietlife.utils.jpa.JpaUtils
import java.util.*

@Service
@Transactional
class RegisterServiceService(
    private val i18n: I18n,
    private val modelMapper: ModelMapper,
    val eventPublisher: ApplicationEventPublisher,
    private val registerServiceRepository: RegisterServiceRepository,
    private val registerRepository: RegisterRepository,
    private val registerOrderService: RegisterOrderService,
    private val objectMapper: ObjectMapper,
    private val adminClient: AdminClient,
    private val lisClient: LisClient,
    private val requestUtils: RequestUtils,
    private val examService: ExamService,
    private val jpaUtils: JpaUtils,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    @EventListener
    fun onRegisterServiceExecutedEvent(event: RegisterServiceExecutedEvent) {
        val registerServices = registerServiceRepository.findAllByRegisterOrderId(event.registerOrderId)
        registerServices.forEach {
            it.status = RegisterServiceStatus.EXECUTED
        }
    }


    fun save(registerServiceEntity: RegisterServiceEntity): RegisterServiceEntity {
        return registerServiceRepository.save(registerServiceEntity)
    }

    fun saveAll(registerServices: List<RegisterServiceEntity>): List<RegisterServiceEntity> {
        return registerServiceRepository.saveAll(registerServices)
    }


    //Tiep nhan
    fun savePrescribedService(
        registerRequest: RegisterRequest, patient: PatientEntity, register: RegisterEntity,
    ): RegisterServiceEntity {
        val isCombo = registerRequest.registerPoliciesInfo?.combos?.isNotEmpty() ?: false
        val areaIdFeign = registerRequest.registerServiceInfo?.deptService?.let { deptId ->
            adminClient.getByCategoryNameAndId<LinkedHashMap<String, Any>>(
                "DEPARTMENT",
                deptId
            ).run {
                if (this.status == HttpStatus.OK.value()) {
                    (this.data?.getOrDefault("areaId", null) as String?)?.let { areaId ->
                        UUID.fromString(areaId)
                    }
                } else {
                    null
                }
            }
        }
        val service =
            registerRequest.registerServiceInfo?.serviceId?.let { serviceId ->
                adminClient.getServiceByIdDetail(
                    serviceId
                )
            }
                ?.run {
                    if (this.status == HttpStatus.OK.value()) {
                        this.data
                    } else {
                        null
                    }
                }
        val registerServiceEntity = RegisterServiceEntity().apply {
            registerRequest.registerServiceInfo?.let {
                id = it.id
                serviceId = it.serviceId!!
                serviceGroupId = service?.serviceGroupId
                serviceTypeId = service?.serviceTypeId
                deptService = it.deptService
                patientId = patient.id!!
                registerId = register.id!!
                regNum = register.code!!
                typePriceId = it.priceTypeId
                deptService = it.deptService
                price = it.price
                this.isCombo = isCombo
                comboId =
                    if (isCombo) registerRequest.registerPoliciesInfo?.combos?.first()?.comboId else null
                comboPrice = if (isCombo) it.price else null
                quantity = 1
//                registerOrderId = registerOrder?.id
//                registerOrderNumber = registerOrder?.registerOrderNumber
                if (registerRequest.registerInfo?.noFees == true) {
                    status = RegisterServiceStatus.PENDING_PAYMENT
                    feeStatus = FeeStatus.UNPAID
                } else {
                    status = RegisterServiceStatus.CREATED
                    feeStatus = FeeStatus.UNPAID
                }

                //TODO: get user logged in
                deptOrder =
                    registerRequest.deptId
                userOrder = requestUtils.getUserId()

                areaId = areaIdFeign

            }
        }

        return savePrescribedServiceEntities(register.id!!, null, mutableListOf(registerServiceEntity)).first()
    }

    //Chi Dinh Kham Benh
    @Transactional
    fun savePrescribedServices(
        registerId: UUID, examId: UUID, prescribedServices: List<PrescribedService>,
    ): List<RegisterServiceEntity> {
        val prescribedServiceEntities = prescribedServices.map { prescribedService ->
            RegisterServiceEntity().apply {
                modelMapper.map(prescribedService, this)
                status = RegisterServiceStatus.PENDING_PAYMENT
            }
        }
        return savePrescribedServiceEntities(registerId, examId, prescribedServiceEntities)
    }

    //Chi Dinh Le
    fun savePrescribedServices(
        registerId: UUID, prescribedServices: List<PrescribedService>,
    ): List<RegisterServiceEntity> {
        val prescribedServiceEntities = prescribedServices.map { prescribedService ->
            RegisterServiceEntity().apply {
                modelMapper.map(prescribedService, this)
                status = RegisterServiceStatus.PENDING_PAYMENT
            }
        }
        return savePrescribedServiceEntities(registerId, null, prescribedServiceEntities)
    }

    fun getPrescribedServices(registerId: UUID, examId: UUID) =
        registerServiceRepository.findByRegisterIdAndExamId(registerId, examId)

    fun getPrescribedServices(registerId: UUID) = registerServiceRepository.findByRegisterId(registerId)

    fun findById(id: UUID): RegisterServiceEntity {
        return registerServiceRepository.findById(id)
            .orElseThrow { NotFoundException("registerService.notFound", "RegisterService not found: $id") }
    }

    fun updateLstRegisterService(
        lstRegisterService: List<RegisterServiceEntity>,
    ): List<RegisterServiceEntity> {
        try {
            val lstRegisterServiceId = lstRegisterService.mapNotNull { it.id }
            val lstRSServiceTypeKB = registerServiceRepository.findByIdsAndServiceTypeId(lstRegisterServiceId)
            examService.saveExamAfterPayment(lstRSServiceTypeKB)
            val inputIds = lstRegisterService.mapNotNull { it.id }
            val existingById = registerServiceRepository.findAllById(inputIds)
                .associateBy { it.id }

            val updatedEntities = lstRegisterService.mapNotNull { input ->
                input.id?.let { id ->
                    existingById[id]?.apply {
                        modelMapper.map(input, this)
                    }
                }
            }

            return registerServiceRepository.saveAll(updatedEntities)
        } catch (e: Exception) {
            logger.error("Error updating register services after payment: ${e.message}", e)
            throw e
        }
    }

    fun findFirstByRegisterIdOrderByCreatedTime(registerId: UUID): RegisterServiceEntity? {
        return registerServiceRepository.findFirstByRegisterIdOrderByCreatedAtDesc(registerId)
    }

    fun getWaitingPatientService(serviceId: UUID): List<PatientWaitingServiceProjection> {
        return registerServiceRepository.findAllWaitingPatientService(
            serviceId = serviceId,
            siteId = requestUtils.getSiteId()
        )
    }

    fun isRegisterIsPaid(registerId: UUID): Boolean {
        return registerServiceRepository.isRegisterIdPaid(registerId)
    }

    fun getLstRSCoordination(
        request: RegisterServiceCoordinationRequest, pageable: Pageable,
    ): List<RegisterServiceCoordination> {
        return registerServiceRepository.getLstRSCoordination(request, pageable)
    }

    fun statisticsRegisterService(
        request: RegisterServiceCoordinationRequest, pageable: Pageable,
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

    fun editPrescribedService(
        registerId: UUID,
        examId: UUID?,
        prescribedServices: List<RegisterServiceEntity>,
    ): List<RegisterServiceEntity> {
//        if (examId == null) {
//            val registerServices =
//                registerServiceRepository.findAllByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId)
//
//            val executedServiceIds =
//                registerServices.filter {
//                    it.status == RegisterServiceEntity.RegisterServiceStatus.EXECUTED
//                }.map { it.serviceId }
//
//            val prescribedServiceIds = prescribedServices.map { it.serviceId }
//
//            val unexecutedServiceIds =
//                registerServices.filter {
//                    it.status == RegisterServiceEntity.RegisterServiceStatus.PENDING_EXECUTION
//                            || it.status == RegisterServiceEntity.RegisterServiceStatus.CREATED
//                }.map { it.serviceId }
//
//            prescribedServiceIds.filter { it !in executedServiceIds }.forEach { serviceId ->
//                val serviceName = adminClient.getServiceById(serviceId!!).run {
//                    if (status == HttpStatus.OK.value()) data?.name else throw NotFoundException(
//                        "service.NotFound",
//                        "$serviceId not found"
//                    )
//                }
//                throw OperationException("edit.registerService.invalid", "Không thể xóa dịch vụ đã thực hiện.")
//            }
//
//        }
        return emptyList()
    }

    //LIEN KET CLS & LIS
    fun savePrescribedServiceEntities(
        registerId: UUID, examId: UUID?, prescribedServices: List<RegisterServiceEntity>,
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

        // VALIDATE registerId, serviceIds, serviceGroupIds EXISTS
        val register = registerRepository.findById(registerId)
            .orElseThrow { RegisterNotFoundException("notFound", "RegisterNotFoundException") }

        val serviceIds = prescribedServices.map { prescribedService -> prescribedService.serviceId!! }

        val services = adminClient.getAllServiceDetailByIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data!! else throw RegisterServiceOperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }
        if (serviceIds.size != services.size)
            throw ValidationException("service.notFound", "service.notFound")

        val serviceMap = services.associateBy(ServiceFeignResponse::id)

        val serviceGroupIds =
            services.map { it.serviceGroupId!! }.toSet()
        val serviceGroups = adminClient.searchServiceGroup(serviceGroupIds).run {
            if (status == HttpStatus.OK.value()) this.data.content else throw ValidationException(
                "serviceGroup.notFound",
                "serviceGroupIds not found"
            )
        }
        val serviceGroupMap = serviceGroups.associateBy { it.id }
        val serviceGroupCodeMap = serviceGroups.associate { it.id to it.code }

        if (serviceGroupIds.size != serviceGroupCodeMap.keys.size)
            throw ValidationException("service.notFound", "service.notFound")


        // TAO PHIEU CHI DINH & TACH PHIEU KHI CO DICH VU GUI NGOAI

        //  ServiceGroupCode | Service Name | isOutService  |
        //  XNSH             | GLU          |true           |
        //  XNSH             | URC          |false          |
        //  XNSH            | ALT           |true          |
        //  XNSH             | AXLT         |false          |
        //
        var registerOrders = prescribedServices.groupBy { serviceMap[it.serviceId]!!.isOutService }
            .map { (isOutService, group) ->
                val prescribedServiceGroupMap = group.groupBy { serviceMap[it.serviceId]!!.serviceGroupId }
                prescribedServiceGroupMap.keys.map { serviceGroupId ->
                    val first = prescribedServiceGroupMap[serviceGroupId]!!.first()
                    RegisterOrderEntity().apply {
                        this@apply.isOutService = isOutService
                        modelMapper.map(first, this)
                        this@apply.serviceGroupId = serviceGroupId
                        siteId = requestUtils.getSiteId()
                        regNum = register.code
                        patientId = register.patientId
                        this@apply.registerId = register.id
                        this@apply.examId = examId
                        registerOrderNumber = registerOrderService.generateServiceDocNum(
                            serviceGroupCodeMap[serviceMap[first.serviceId]?.serviceGroupId] ?: "", register
                        )
                        serviceTypeId = serviceGroupMap[serviceMap[first.serviceId]?.serviceGroupId!!]?.typeId
                        deptOrder = first.deptOrder
                        userOrder = first.userOrder
                        status = RegisterOrderStatus.CREATED
                    }
                }
            }.flatMap { it }

        registerOrders = registerOrderService.saveAll(registerOrders)


        // MAP registerOrderId cho RegisterServices & SAVE RegisterServices
        val registerOrderByServiceGroupMap =
            registerOrders.associateBy { it -> "${it.isOutService}${it.serviceGroupId}" }

        var registerServices = prescribedServices.map {
            modelMapper.map(it, this)
            val service =
                serviceMap[it.serviceId] ?: throw ValidationException(
                    "service.notFound",
                    "serviceId not found"
                )
            val registerOrder =
                registerOrderByServiceGroupMap["${serviceMap[it.serviceId]?.isOutService}${serviceMap[it.serviceId]?.serviceGroupId}"]
                    ?: throw ValidationException(
                        "registerOrder.notFound",
                        " not found registerOrder in service.serviceGroupId"
                    )
            it.apply {
                this.registerId = register.id
                regNum = register.code
                patientId = register.patientId
                serviceGroupId = service.serviceGroupId
                registerOrderId = registerOrder.id
                registerOrderNumber = registerOrder.registerOrderNumber
                serviceTypeId = registerOrder.serviceTypeId
                orderType = RegisterServiceEntity.OrderType.BY_REGISTER
            }
        }

        registerServices = registerServiceRepository.saveAll(registerServices)

        val serviceGroupCodes =
            listOf(
                ServiceGroupCode.XNHH.code,
                ServiceGroupCode.XNSH.code,
                ServiceGroupCode.XNNT.code
            )

        //CLS -> LIS
        //Gui toi Lis service API
        try {
            val _2LisServices = registerServices.filter {
                serviceMap[it.serviceId]!!.isLis == true && serviceGroupCodeMap[it.serviceGroupId] in serviceGroupCodes
            }.map {
                objectMapper.convertValue(it, RegisterServiceEntity::class.java).apply {
                    id = null
                }
            }
            val registerOrderMap = registerOrders.associateBy { it.id }
            val _2LisOrders = _2LisServices.map {
                objectMapper.convertValue(registerOrderMap[it.registerOrderId], RegisterOrderEntity::class.java).apply {
                    id = null
                }
            }
            eventPublisher.publishEvent(Cls2LisServiceSentEvent(orders = _2LisOrders, orderDetails = _2LisServices))
        } catch (e: Exception) {
            //DAM bao LIS service loi ko anh hưởng tới hệ thống
        }


        //Push Event các service XN, CDHA, TDCN, PTTT xử lý tiếp nghiệp vụ

        val serviceGroupTypeMap = serviceGroups.associate { it.id to it.typeCode }
        //CLS -> XN
        registerServices.filter {
            serviceGroupTypeMap[it.serviceGroupId] == ServiceType.XN.code
        }.map { registerService ->
            modelMapper.map(registerService, LisPrescribedService::class.java).apply {
                serviceGroupCode = serviceGroupCodeMap[registerService.serviceGroupId]
                testParameter = serviceMap[registerService.serviceId]?.testParameter!!
                serviceCode = serviceMap[registerService.serviceId]?.code
            }
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(LisPrescribedServiceEvent(it))
        }

        //CLS -> Radiology (Chuan Doan Hinh ANH)
        registerServices.filter {
            serviceGroupTypeMap[it.serviceGroupId] == ServiceType.CDHA.code
        }.map { registerService ->
            modelMapper.map(registerService, ClsPrescribedService::class.java).apply {
                serviceGroupCode = serviceGroupCodeMap[registerService.serviceGroupId]
                testParameter = serviceMap[registerService.serviceId]?.testParameter!!
                registerServiceId = registerService.id
            }
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(RadiologyPrescribedServiceEvent(it))
        }
        return registerServices
    }
}