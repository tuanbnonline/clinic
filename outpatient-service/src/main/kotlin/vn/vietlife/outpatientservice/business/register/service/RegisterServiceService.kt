package vn.vietlife.outpatientservice.business.register.service

import jakarta.servlet.http.HttpServletResponse
import org.apache.commons.lang3.StringUtils
import org.modelmapper.ModelMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.constant.BATCH_SIZE
import vn.vietlife.constant.MAX_PAGE_SIZE_EXPORT
import vn.vietlife.constant.MIN_PAGE_SIZE_EXPORT
import vn.vietlife.core.config.I18n
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.*
import vn.vietlife.core.constant.payment.DiscountReasonCode
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.exporter.ExcelExporter
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegistrationServiceDeletedEvent
import vn.vietlife.outpatientservice.business.event.RegistrationServicePendingEvent
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.PrescribedServiceResponse
import vn.vietlife.outpatientservice.business.examination.dto.response.projection.PrescribedServicesProjection
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterServiceInformation
import vn.vietlife.outpatientservice.business.register.dto.request.registerservice.*
import vn.vietlife.outpatientservice.business.register.dto.response.ExportMedicalHistoryLookupPrescribedServiceDTO
import vn.vietlife.outpatientservice.business.register.dto.response.PatientWaitingServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPromotionService
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterPromotionTier
import vn.vietlife.outpatientservice.business.register.dto.response.projection.PrescribedServiceProjection
import vn.vietlife.outpatientservice.business.register.dto.response.projection.UnregisteredConsumableRegisterServices
import vn.vietlife.outpatientservice.business.register.dto.response.registerservice.*
import vn.vietlife.outpatientservice.business.register.entity.PacsGenerateSeq
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterNotFoundException
import vn.vietlife.outpatientservice.business.register.exception.RegisterServiceOperationException
import vn.vietlife.outpatientservice.business.register.repository.*
import vn.vietlife.service.JdbcStreamingService
import vn.vietlife.utils.*
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.FileClient
import vn.vietlife.api.internal.PaymentInternalApi
import vn.vietlife.utils.feign.dto.request.DiscountRequest
import vn.vietlife.utils.feign.dto.request.DiscountServiceRequest
import vn.vietlife.utils.feign.dto.request.FeeDiscountRequest
import vn.vietlife.utils.feign.dto.request.pacs.*
import vn.vietlife.utils.feign.dto.request.pacs.PatientResource
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedServiceFeignRequest
import vn.vietlife.utils.feign.dto.response.CategoryFeignResponseDTO
import vn.vietlife.utils.feign.dto.response.ServiceFeignResponse
import vn.vietlife.utils.feign.dto.response.ServiceGroupFeignResponse
import vn.vietlife.utils.feign.pacs.*
import java.math.BigDecimal
import java.sql.ResultSet
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.stream.Collectors

@Service
@Transactional
class RegisterServiceService(
    private val i18n: I18n,
    private val modelMapper: ModelMapper,
    val eventPublisher: ApplicationEventPublisher,
    private val registerServiceRepository: RegisterServiceRepository,
    private val registerOrderService: RegisterOrderService,
    private val adminClient: AdminClient,
    private val requestUtils: RequestUtils,
    private val examRepository: ExamRepository,
    private val registerRepository: RegisterRepository,
    private val registerOrderRepository: RegisterOrderRepository,
    private val pacsFeignClient: PacsFeignClient,
    private val patientRepository: PatientRepository,
    private val pacsRepository: PacsRepository,
    private val fileClient: FileClient,
    private val paymentClient: PaymentInternalApi, // P2: port noi bo - cung transaction
    private val registerPolicyService: RegisterPolicyService,
    @Value("\${pacs.ris.ip}")
    private val pacsRisIp: String,
    private val jdbcStreamingService: JdbcStreamingService,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    // Executor riêng cho logging async để không block luồng chính
    private val logExecutor: ExecutorService = Executors.newFixedThreadPool(5)

    @EventListener
    fun onRegisterServiceExecutedEvent(event: RegisterServiceExecutedEvent) {
        val registerServices = findById(event.registerServiceId)
        registerServices.status = RegisterServiceStatus.EXECUTED
    }

    fun save(registerServiceEntity: RegisterServiceEntity): RegisterServiceEntity {
        registerOrderService.updateRegisterOrderStatus(
            registerServiceEntity.registerOrderId,
            registerServiceEntity.registerOrderNumber
        )
        return registerServiceRepository.save(registerServiceEntity)
    }

    fun saveAll(registerServices: List<RegisterServiceEntity>): List<RegisterServiceEntity> {
        registerServiceRepository.saveAll(registerServices)

        // Gửi log bất đồng bộ trong executor riêng để không block luồng chính
        logExecutor.execute {
            try {
                val serviceIds = registerServices.mapNotNull { it.serviceId }
                val lstRegisterServiceIsPacs = registerServiceRepository.getLstRegisterServiceIsPacs(serviceIds)
                if (lstRegisterServiceIsPacs.isNotEmpty()) {
                    lstRegisterServiceIsPacs.forEach { item ->
                        // xử lý từng item
                        createOrderToPacs(item)
                    }
                }
            } catch (ex: Exception) {
                // Catch tất cả exception để không ảnh hưởng đến luồng chính
                logger.error(
                    "Create order to Pacs error after payment",
                    ex
                )
            }
        }
        val registerOrderIdSet = registerServices.mapTo(mutableSetOf()) { it.registerOrderId }
        registerOrderIdSet.forEach {
            registerOrderService.updateRegisterOrderStatus(it)
        }

        return registerServices
    }

    fun getActiveCategories(categoryName: String, categoryIds: List<UUID>): List<CategoryFeignResponseDTO> {
        val response = adminClient.getActiveCategoryByIds(categoryName, categoryIds)
        if (response.status == 200) {
            return response.data ?: listOf()
        }
        return listOf()
    }

    fun validateByServiceIdIn(serviceIds: Set<UUID>): List<ServiceFeignResponse> {
        if (serviceIds.isEmpty()) return emptyList()
        //Trong adminClient.findAllServiceGroupByIdIn mac dinh Pageable.unpaged()
        val services = adminClient.findAllServiceDetailByIdIn(serviceIds).run {
            if (status == HttpStatus.OK.value()) this.data!! else throw RegisterServiceOperationException(
                code = "notFound",
                message = i18n.getMessage("registerService.notFound")
            )
        }
        if (serviceIds.size != services.size)
            throw ValidationException("serviceId.size.invalid", "Số lượng dịch vụ không khớp")
        return services
    }

    fun validateByServiceGroupIdIn(serviceGroupIds: Set<UUID>): List<ServiceGroupFeignResponse> {
        if (serviceGroupIds.isEmpty()) return emptyList()
        //Trong adminClient.findAllServiceGroupByIdIn mac dinh Pageable.unpaged()
        val serviceGroups = adminClient.findAllServiceGroupByIdIn(serviceGroupIds).run {
            if (status == HttpStatus.OK.value()) this.data.content else throw ValidationException(
                "serviceGroup.notFound",
                "Không tìm thấy nhóm dịch vụ"
            )
        }
        if (serviceGroupIds.size != serviceGroups.size)
            throw ValidationException("serviceId.size.invalid", "Số lượng dịch vụ không khớp")
        return serviceGroups
    }

    @Transactional
    fun savePrescribedServices(
        registerId: UUID,
        examId: UUID?,
        prescribedServices: List<PrescribedService>,
    ): PrescribedServiceResponse {
        val register = registerRepository.findById(registerId)
            .orElseThrow { RegisterNotFoundException("notFound", "Không tìm thấy hồ sơ tiếp nhận") }
        val siteId = requestUtils.getSiteId()

        val newServices = prescribedServices.filter { it.registerServiceId == null && !it.isDeleted!! }.toMutableList()
        val updatedServices = prescribedServices.filter { it.registerServiceId != null && !it.isDeleted!! }
        val deletedServices = prescribedServices.filter { it.registerServiceId != null && it.isDeleted == true }

        val pacRegisterServices = mutableListOf<RegisterServiceEntity>()
        val deleteRegisterIds = mutableSetOf<UUID>()
        val updateRegisterIds = mutableSetOf<UUID>()

        val registerServices = mutableListOf<RegisterServiceEntity>()

        if (deletedServices.isNotEmpty()) {
            registerServices.addAll(deletedServices.map {
                RegisterServiceEntity(id = it.registerServiceId, isDeleted = true)
            })
            deleteRegisterIds.addAll(deletedServices.mapNotNull { it.registerServiceId })
        }

        if (updatedServices.isNotEmpty()) {
            val registerServiceIds = updatedServices.mapNotNull { it.registerServiceId }
            val registerOrderIds = updatedServices.mapNotNull { it.registerOrderId }
            val mapUpdatedServices = updatedServices.associateBy { it.registerServiceId }

            val savedRegisterServices =
                registerServiceRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(registerServiceIds)
            val savedRegisterOrders = registerOrderRepository.findByIdIn(registerOrderIds)
            val mapPrescribedServices = prescribedServices.associateBy { it.registerServiceId }
            val mapRegisterOrders = savedRegisterOrders.associateBy { it.id }

            val (changedDepartmentPrescribedServices, changedOtherPrescribedServices) = updatedServices.partition { s ->
                val registerOrder = s.registerOrderId?.let { mapRegisterOrders[it] }
                registerOrder != null && registerOrder.deptService != s.deptService
            }

            if (changedOtherPrescribedServices.isNotEmpty()) {
                val mapChangedOthers = changedOtherPrescribedServices.associateBy { it.registerServiceId }
                val changedOtherServices = savedRegisterServices.filter { mapChangedOthers[it.id] != null }
                changedOtherServices.forEach { s ->
                    mapPrescribedServices[s.id]?.let { source ->
                        s.typePriceId = source.typePriceId
                        s.isCombo = source.isCombo
                        s.priceId = source.priceId
                        s.price = source.price
                        s.deptService = source.deptService
                        s.quantity = source.quantity
                        s.additionalFee = source.additionalFee
                        s.cost = source.cost ?: ((source.price ?: BigDecimal.ZERO).plus(
                            source.additionalFee ?: BigDecimal.ZERO
                        )).multiply(BigDecimal(source.quantity ?: 0))
                    }
                }
                registerServices.addAll(changedOtherServices)
                updateRegisterIds.addAll(changedOtherServices.mapNotNull { it.id })
            }

            if (changedDepartmentPrescribedServices.isNotEmpty()) {
                val services =
                    (adminClient.findAllServiceDetailByIdIn(changedDepartmentPrescribedServices.mapNotNull { it.serviceId }
                        .toSet()).data ?: listOf()).associateBy { it.id }

                val changedDepartmentServices =
                    changedDepartmentPrescribedServices.mapNotNull { mapUpdatedServices[it.registerServiceId] }
                mapRegisterOrders(changedDepartmentServices, register, examId, siteId!!)
                registerServices.addAll(changedDepartmentServices.map {
                    RegisterServiceEntity(
                        register,
                        it,
                        examId,
                        siteId,
                        services[it.serviceId]?.serviceTypeId
                    )
                })
            }
        }

        var newRegisterServices = mutableListOf<RegisterServiceEntity>()
        if (newServices.isNotEmpty()) {
            val newServiceIds = newServices.mapNotNull { it.serviceId }
            val examServiceIds = examRepository.findMedicalExamServices(newServiceIds)
            val examServices = newServices.filter { examServiceIds.indexOf(it.serviceId) >= 0 }
            val restServices = newServices - examServices.toSet()

            val services =
                (adminClient.findAllServiceDetailByIdIn(newServiceIds.toSet()).data ?: listOf()).associateBy { it.id }

            examServices.forEach {
                val countExam = examRepository.countByRegisterId(registerId)
                val exam = examRepository.save(
                    ExamEntity(
                        siteId = siteId,
                        registerId = registerId,
                        patientId = register.patientId,
                        serviceId = it.serviceId,
                        deptId = it.deptService,
                        doctorId = requestUtils.getEmployeeId(),
                        examNumber = register.code + "-" + (countExam + 1),
                        examDocType = ExaminationDocType.SECONDARY,
                        examDate = LocalDate.now(),
                        examTime = LocalDateTime.now(),
                        examStatus = ExaminationStatus.NEW
                    )
                )

                mapRegisterOrders(listOf(it), register, exam.id, siteId!!)
                registerServices.add(
                    RegisterServiceEntity(
                        register,
                        it,
                        if (it.source == RegisterServiceSource.EXAM) examId else null,
                        siteId,
                        services[it.serviceId]?.serviceTypeId
                    )
                )
            }

            mapRegisterOrders(restServices, register, examId, siteId!!)
            newRegisterServices = registerServiceRepository.saveAll(restServices.map {
                val service = services[it.serviceId]
                var pacsCode: String? = null
                if (service != null && service.isPacs == true) {
                    pacsCode = generateCodeByTableNameAndDate()
                }

                RegisterServiceEntity(
                    register,
                    it,
                    examId,
                    siteId,
                    services[it.serviceId]?.serviceTypeId,
                    pacsCode
                )
            })
            pacRegisterServices.addAll(newRegisterServices)
        }

        pacRegisterServices.addAll(registerServiceRepository.saveAll(registerServices))

        // Gửi log bất đồng bộ trong executor riêng để không block luồng chính
        logExecutor.execute {
            try {
                prescribePacs(register, pacRegisterServices, deleteRegisterIds, updateRegisterIds)

            } catch (ex: Exception) {
                // Catch tất cả exception để không ảnh hưởng đến luồng chính
                logger.error(
                    "Create order to Pacs error",
                    ex
                )
            }
        }

        //Anh Cử xử lý tiếp sinh SID theo newRegisterServices, deletedServices
        creatSID(newRegisterServices, deletedServices)

        createDiscountFromPromotion(register, newRegisterServices)

        registerOrderService.updateRegisterOrderStatusByRegisterId(registerId)

        return getPrescribedServices(register.id!!, examId)
    }

    fun creatSID(newRegisterServices: MutableList<RegisterServiceEntity>, deletedServices: List<PrescribedService>) {
        val newRegisterServiceIds = newRegisterServices.map { it.id!! }
        val registerServiceMoreInfo = registerServiceRepository.getResgisterServicesMoreInfoByIds(newRegisterServiceIds)
        //Những id có trả kết quả
        val registerServiceIdNotResultFalse =
            registerServiceMoreInfo.filter { it.getNotResult() == false }.mapNotNull { it.getId() }

        registerServiceIdNotResultFalse.takeIf { it.isNotEmpty() }?.let {
            eventPublisher.publishEvent(RegistrationServicePendingEvent(it))
        }

        val serviceGroupIds = deletedServices.map { it.serviceGroupId!! }.toSet()
        val serviceGroupMap = adminClient.findAllServiceGroupByIdIn(serviceGroupIds).run {
            if (status == HttpStatus.OK.value()) data.content else throw OperationException(
                "findAllServiceGroupByIdIn.Failed",
                message!!
            )
        }.associateBy { it.id }

        deletedServices.map {
            DeletedServiceFeignRequest().apply {
                registerOrderId = it.registerOrderId
                registerServiceId = it.registerServiceId
                serviceTypeCode = serviceGroupMap[it.serviceGroupId]!!.typeCode
                serviceGroupId = it.serviceGroupId
                serviceGroupCode = serviceGroupMap[it.serviceGroupId]!!.code
            }
        }.let {
            eventPublisher.publishEvent(RegistrationServiceDeletedEvent(it))
        }
    }

    fun prescribePacs(
        register: RegisterEntity,
        pacRegisterServices: List<RegisterServiceEntity>,
        deletedRegisterIds: Set<UUID>,
        updatedRegisterIds: Set<UUID>,
    ) {
        if (register.noFees == true) {
            val registerServiceIdSet = pacRegisterServices.mapNotNull { it.id }.toSet()

            val deletedPacCodes = pacRegisterServices.filter { it.id in deletedRegisterIds }.mapNotNull { it.pacsCode }
            val updatedRegisterServices =
                pacRegisterServices.filter { it.id in updatedRegisterIds && it.pacsCode != null }
            val newRegisterServiceIds = registerServiceIdSet - deletedRegisterIds - updatedRegisterIds
            val newRegisterServices =
                pacRegisterServices.filter { it.id in newRegisterServiceIds && it.pacsCode != null }

            deletedPacCodes.forEach {
                deletedOrderInPacs(it)
            }

            updatedRegisterServices.forEach {
                updateOrderToPacs(it)
            }

            newRegisterServices.forEach {
                createOrderToPacs(it)
            }
        }
    }

    fun mapRegisterOrders(
        prescribedService: List<PrescribedService>,
        register: RegisterEntity,
        examId: UUID?,
        siteId: UUID,
    ) {
        val serviceIds = prescribedService.mapNotNull { it.serviceId }
        val serviceGroupIds = prescribedService.mapNotNull { it.serviceGroupId }
        val services = getActiveCategories("SERVICE", serviceIds)
        val serviceGroups = getActiveCategories("SERVICE_GROUP", serviceGroupIds)
        val mapServices = services.associateBy { it.id!! }
        val mapServiceGroup = serviceGroups.associateBy { it.id!! }

        val registerOrders = saveRegisterOrders(
            siteId,
            register,
            examId,
            prescribedService,
            mapServices,
            mapServiceGroup
        )

        registerOrders.forEach { registerOrder ->
            val itemsInGroup = prescribedService.filter {
                it.serviceGroupId == registerOrder.serviceGroupId &&
                        it.deptService == registerOrder.deptService &&
                        mapServices[it.serviceId]?.isOutService == registerOrder.isOutService
            }
            itemsInGroup.forEach { service ->
                service.registerOrderId = registerOrder.id
                service.registerOrderNumber = registerOrder.registerOrderNumber
            }
        }
    }

    fun saveRegisterOrders(
        siteId: UUID,
        register: RegisterEntity,
        examId: UUID?,
        services: List<PrescribedService>,
        mapServices: Map<UUID, CategoryFeignResponseDTO>,
        mapServiceGroup: Map<UUID, CategoryFeignResponseDTO>,
    ): List<RegisterOrderEntity> {
        val registerOrders = services
            .groupBy { Triple(it.serviceGroupId, it.deptService, mapServices[it.serviceId]!!.isOutService) }
            .map { (key, items) ->
                val (serviceGroupId, deptService, isOutService) = key
                val firstService = items.first()
                RegisterOrderEntity(
                    siteId = siteId,
                    regNum = register.code,
                    patientId = register.patientId,
                    registerId = register.id,
                    examId = examId,
                    registerOrderNumber = registerOrderService.generateServiceDocNum(
                        mapServiceGroup[serviceGroupId]?.code ?: "", register
                    ),
                    isOutService = isOutService,
                    serviceGroupId = serviceGroupId,
                    deptService = deptService,
                    deptOrder = firstService.deptOrder ?: requestUtils.getDepartmentId(),
                    userOrder = firstService.userOrder ?: requestUtils.getEmployeeId(),
                    status = RegisterOrderStatus.CREATED,
                    paymentStatus = RegisterOrderPaymentStatus.UN_PAID,
                    scope = Scope.OUTPATIENT.name,
                    serviceTypeId = mapServiceGroup[serviceGroupId]?.typeId
                )
            }

        return registerOrderRepository.saveAll(registerOrders)
    }

    fun createDiscountFromPromotion(register: RegisterEntity, registerServices: List<RegisterServiceEntity>) {
        try {
            if (registerServices.isEmpty()) return

            val promotionServices = registerPolicyService.registerPromotionServices(register.id!!)
            val promotionTiers = registerPolicyService.registerPromotionTiers(register.id!!)
            val programIds =
                (promotionServices.mapNotNull { it.programId } + promotionTiers.mapNotNull { it.promotionId }).toSet()
            if (programIds.isEmpty()) return

            val discountReason = adminClient.getCategoryByCode(DiscountReasonCode.PROMOTION_PROGRAM.name).let {
                if (it.status == 200) it.data else null
            }

            val discounts = mutableListOf<FeeDiscountRequest>()

            for (programId in programIds) {
                val services = promotionServices.filter { it.programId == programId }
                val tiers = promotionTiers.filter { it.promotionId == programId }.sortedBy { it.fromItemIndex }
                val (promoItems, usedByPromo) = collectPromotionServiceDiscounts(registerServices, services)
                val (tierItems, _) = collectTierDiscounts(registerServices, tiers, usedByPromo)
                val discountServices = promoItems + tierItems
                if (discountServices.isEmpty()) continue

                val programCode = services.firstOrNull()?.programCode ?: tiers.firstOrNull()?.programCode
                val totalDiscount = discountServices.fold(BigDecimal.ZERO) { acc, d -> acc.add(d.discountAmount) }
                val discountRequest = FeeDiscountRequest(
                    DiscountRequest(
                        discountReason = discountReason?.id,
                        discountType = 2,
                        discountMethod = 1,
                        discountAmount = totalDiscount,
                        description = "",
                        patientId = register.patientId,
                        registerId = register.id,
                        discountRef = programId,
                        discountRefNo = programCode,
                        discountReasonCode = DiscountReasonCode.PROMOTION_PROGRAM,
                    ),
                    discountServices,
                )
                discounts.add(discountRequest)
            }
            paymentClient.saveFeeDiscounts(discounts)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun collectPromotionServiceDiscounts(
        registerServices: List<RegisterServiceEntity>,
        psList: List<RegisterPromotionService>,
    ): Pair<List<DiscountServiceRequest>, Set<UUID>> {
        val result = mutableListOf<DiscountServiceRequest>()
        val used = mutableSetOf<UUID>()
        for (rs in registerServices) {
            val ps = psList.find { it.serviceId == rs.serviceId } ?: continue
            used.add(rs.id!!)
            val qty = (rs.quantity ?: 1).toBigDecimal()
            val total = (rs.price ?: BigDecimal.ZERO).multiply(qty)
            val discountAmount = when {
                ps.discountValue != null && ps.discountValue!! > BigDecimal.ZERO ->
                    ps.discountValue!!.min(total)

                ps.discountRate != null && ps.discountRate!! > 0 ->
                    total.multiply(ps.discountRate!!.toBigDecimal())
                        .divide(BigDecimal(100), 2, java.math.RoundingMode.HALF_UP)

                else -> BigDecimal.ZERO
            }
            val intoMoney = total.subtract(discountAmount).max(BigDecimal.ZERO)
            result.add(
                DiscountServiceRequest(
                    registerServiceId = rs.id!!,
                    discountAmount = discountAmount,
                    intoMoney = intoMoney,
                    realRevenue = intoMoney,
                )
            )
        }
        return result to used
    }

    private fun collectTierDiscounts(
        registerServices: List<RegisterServiceEntity>,
        tierList: List<RegisterPromotionTier>,
        excludedIds: Set<UUID>,
    ): Pair<List<DiscountServiceRequest>, Set<UUID>> {
        val result = mutableListOf<DiscountServiceRequest>()
        val used = excludedIds.toMutableSet()
        // fromItemIndex / toItemIndex are 1-based positions in the full group list (sorted by unit price), not in a shrinking "remaining" list
        val orderedFullByGroup = registerServices
            .filter { it.id !in excludedIds && it.serviceGroupId != null }
            .groupBy { it.serviceGroupId!! }
            .mapValues { (_, rows) -> rows.sortedBy { it.price ?: BigDecimal.ZERO } }

        for (tier in tierList) {
            val orderedFull = orderedFullByGroup[tier.serviceGroupId] ?: continue
            val from1 = (tier.fromItemIndex ?: 1).coerceAtLeast(1)
            val to1 = (tier.toItemIndex ?: from1).coerceAtLeast(from1)
            val from0 = from1 - 1
            if (from0 >= orderedFull.size) continue
            val to0Inclusive = (to1 - 1).coerceAtMost(orderedFull.size - 1)
            if (from0 > to0Inclusive) continue
            val discountPercent = (tier.discountPercent ?: 0.0).toBigDecimal()
            for (rs in orderedFull.subList(from0, to0Inclusive + 1)) {
                if (rs.id in used) continue
                used.add(rs.id!!)
                val qty = (rs.quantity ?: 1).toBigDecimal()
                val total = (rs.price ?: BigDecimal.ZERO).multiply(qty)
                val discountAmount =
                    total.multiply(discountPercent).divide(BigDecimal(100), 2, java.math.RoundingMode.HALF_UP)
                val intoMoney = total.subtract(discountAmount).max(BigDecimal.ZERO)
                result.add(
                    DiscountServiceRequest(
                        registerServiceId = rs.id!!,
                        discountAmount = discountAmount,
                        intoMoney = intoMoney,
                        realRevenue = intoMoney,
                    )
                )
            }
        }
        return result to used
    }

    fun getPrescribedServices(registerId: UUID, examId: UUID?): PrescribedServiceResponse {
        val executeStatuses = listOf(
            RegisterServiceStatus.PENDING_PAYMENT,
            RegisterServiceStatus.EXECUTING,
            RegisterServiceStatus.PENDING_CONFIRMATION,
            RegisterServiceStatus.PENDING_RESULT,
            RegisterServiceStatus.RELEASE_RESULTS,
            RegisterServiceStatus.CANCELED,
            RegisterServiceStatus.EXECUTED
        ).stream()
            .map(Enum<RegisterServiceStatus>::name).collect(
                Collectors.joining(",")
            )

        val registerTotalPrice =
            registerServiceRepository.calculateRegisterPrice(registerId, RegisterServiceStatus.EXECUTED)
        val defaultPriceType = registerRepository.findDefaultPriceTyppe(registerId)
        val prescribedServices: List<PrescribedServicesProjection>
        if (examId != null) {
            prescribedServices = registerServiceRepository.findByRegisterIdAndExamId(
                requestUtils.getSiteId()!!,
                registerId,
                examId,
                executeStatuses,
                RegisterServiceStatus.PENDING_EXECUTION.name,
                FeeStatus.PAID.name,
                requestUtils.getEmployeeId()!!
            )
        } else {
            prescribedServices = registerServiceRepository.findAllPrescribedServiceByRegisterId(
                requestUtils.getSiteId()!!,
                registerId,
                executeStatuses,
                RegisterServiceStatus.PENDING_EXECUTION.name,
                FeeStatus.PAID.name,
                requestUtils.getEmployeeId()!!
            )
        }

        return PrescribedServiceResponse(registerTotalPrice, defaultPriceType, prescribedServices)
    }

    fun findById(id: UUID): RegisterServiceEntity {
        return registerServiceRepository.findById(id)
            .orElseThrow { NotFoundException("registerService.notFound", "Không tìm thấy dịch vụ chỉ định: $id") }
    }

    fun requestCancel(cancelRequest: RegisterServiceRequestCancelRequest): RegisterServiceEntity {
        val registerService = findById(cancelRequest.registerServiceId)

        val uploadedAttachment = cancelRequest.cancelAttachment?.let {
            fileClient.uploadLocalSingleFile(
                it,
                objectId = registerService.id!!,
                ObjectType.REGISTER_SERVICE
            )
        }
        var canceledAttachmentId = cancelRequest.cancelAttachmentId
        if (uploadedAttachment?.status !== null && uploadedAttachment.status == 200) {
            canceledAttachmentId = uploadedAttachment.data!!.id
        }

        registerService.apply {
            requestCancel = true
            cancelReasonId = cancelRequest.cancelReasonId
            cancelDescription = cancelRequest.cancelDescription
            cancelAttachmentId = canceledAttachmentId
            cancelUserId = cancelRequest.cancelUserId
            cancelAt = LocalDateTime.now()
        }

        return registerServiceRepository.save(registerService)
    }

    //update sau khi thanh toan
    fun updateLstRegisterService(
        lstRegisterService: List<RegisterServiceEntity>,
    ): List<RegisterServiceEntity> {
        try {
//            val lstRegisterServiceId = lstRegisterService.mapNotNull { it.id }
//            val lstRSServiceTypeKB = registerServiceRepository.findByIdsAndServiceTypeId(lstRegisterServiceId)
//            examService.saveExamAfterPayment(lstRSServiceTypeKB)
            val inputIds = lstRegisterService.mapNotNull { it.id }
            val existingById = registerServiceRepository.findAllById(inputIds)
                .associateBy { it.id }

            val updatedEntities = lstRegisterService.mapNotNull { input ->
                input.id?.let { id ->
                    existingById[id]?.apply {
                        modelMapper.map(input, this)
                        if (this.isCombo == true && input.isCombo == false) {
                            this.comboId = null
                            this.priceId = input.priceId
                        }
                    }
                }
            }

            val registerServices = registerServiceRepository.saveAll(updatedEntities)

            //update trạng thái thanh toán cho phiếu chỉ định
            val registerOrderIds = registerServices
                .map { it.registerOrderId }
                .distinct()

            val feeStatus = FeeStatus.UNPAID
            val registerOrders = registerOrderRepository.findAllById(registerOrderIds).associateBy { it.id }
            val updatedOrders = registerOrderIds.mapNotNull { orderId ->

                val countUnPaid = registerServiceRepository
                    .countRegisterServiceUnPaidByRegisterOrderId(orderId!!, feeStatus)

                val order = registerOrders[orderId] ?: return@mapNotNull null

                order.paymentStatus =
                    if (countUnPaid > 0) RegisterOrderPaymentStatus.UN_COMPLETE_PAID
                    else RegisterOrderPaymentStatus.COMPLETE_PAID
                order.status = RegisterOrderStatus.PENDING

                order
            }
            registerOrderRepository.saveAll(updatedOrders)

            // sau khi thanh toán check dịch vụ nào làm pacs thì đẩy sang pacs
            // Gửi log bất đồng bộ trong executor riêng để không block luồng chính
            logExecutor.execute {
                try {

                    //thanh toán trước thì mới đẩy sang pacs, thanh toán sau đã đẩy sang pacs từ lúc tiếp nhận rồi
                    updatedEntities.forEach { rs ->
                        if (!rs.pacsCode.isNullOrBlank() && rs.isPayBefore == true) {
                            createOrderToPacs(rs)
                        }
                    }
                } catch (ex: Exception) {
                    // Catch tất cả exception để không ảnh hưởng đến luồng chính
                    logger.error(
                        "Create order to Pacs error after payment",
                        ex
                    )
                }
            }

            return registerServices
        } catch (e: Exception) {
            logger.error("Error updating register services after payment: ${e.message}", e)
            throw e
        }
    }

    fun getAllByRegisterId(registerId: UUID): List<RegisterServiceEntity> {
        return registerServiceRepository.findAllByRegisterIdAndIsDeletedAndIsActive(registerId)
    }

    fun getAllIdByRegisterIdAndNotResultFalse(registerId: UUID): List<RegisterServiceProjection> {
        return registerServiceRepository.getAllIdByRegisterIdAndNotResultFalse(registerId)
    }

    fun findFirstByRegisterIdOrderByCreatedTime(registerId: UUID): RegisterServiceEntity? {
        return registerServiceRepository.findFirstByRegisterIdOrderByCreatedAtDesc(registerId)
    }

    fun findByRegisterIdOrderByCreatedTime(registerId: UUID): List<RegisterServiceProjection>? {
        return registerServiceRepository.findByRegisterIdOrderByCreatedAtDesc(registerId)
    }

    fun getWaitingPatientService(serviceId: UUID, deptType: UUID?): List<PatientWaitingServiceProjection> {
        return registerServiceRepository.findAllWaitingPatientService(
            serviceIds = listOf(serviceId),
            deptType = deptType,
            siteId = requestUtils.getSiteId()
        )
    }

    fun getWaitingPatientServices(serviceIds: List<UUID>, deptType: UUID?): List<PatientWaitingServiceProjection> {
        return registerServiceRepository.findAllWaitingPatientService(
            serviceIds = serviceIds,
            deptType = deptType,
            siteId = requestUtils.getSiteId()
        )
    }

    fun isRegisterIsPaid(registerId: UUID): Boolean {
        return registerServiceRepository.isRegisterIdPaid(registerId)
    }

    fun getLstRSCoordination(
        request: RegisterServiceCoordinationRequest, pageable: Pageable,
    ): List<RegisterServiceCoordination> {
        request.apply {
            siteId = requestUtils.getSiteId()
        }
        return registerServiceRepository.getLstRSCoordination(request, pageable)
    }

    fun statisticsRegisterService(
        request: RegisterServiceCoordinationRequest, pageable: Pageable,
    ): List<RegisterServiceStatistics> {
        request.siteId = requestUtils.getSiteId()!!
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

    fun prescribedServices(registerId: UUID, examId: UUID?, prescribedServices: List<RegisterServiceEntity>) {

    }

    //LIEN KET CLS
    fun editOrSavePrescribedServiceEntities(
        registerId: UUID, examId: UUID?, prescribedServices: List<RegisterServiceEntity>,
    ): List<RegisterServiceEntity> {

        // VALIDATE registerId, serviceIds, serviceGroupIds EXISTS
        val register = registerRepository.findById(registerId)
            .orElseThrow { NotFoundException("notFound", "Không tìm thấy hồ sơ tiếp nhận") }

        val serviceIds = prescribedServices.map { prescribedService -> prescribedService.serviceId!! }.toSet()

        val services = validateByServiceIdIn(serviceIds)

        val serviceMap = services.associateBy(ServiceFeignResponse::id)

        val serviceGroupIds =
            services.map { it.serviceGroupId!! }.toSet()
        val serviceGroups = validateByServiceGroupIdIn(serviceGroupIds)
        val serviceGroupMap = serviceGroups.associateBy { it.id }
        val serviceGroupCodeMap = serviceGroups.associate { it.id to it.code }

//        **Lưu ý: bổ sung tương tự cho chức năng Chỉ định dịch vụ lẻ

        val newPrescribedServices = mutableListOf<RegisterServiceEntity>()
        val editPrescribedServices = mutableListOf<RegisterServiceEntity>()
        val oldRegisterServices =
            registerServiceRepository.findByRegisterIdAndExamIdAndIsDeletedFalseAndIsActiveTrue(registerId, examId)
        if (oldRegisterServices.isNotEmpty()) {
            val oldServiceIds = oldRegisterServices.map { it.serviceId!! }
            val newServiceIds = prescribedServices.map { it.serviceId!! }

            //Tim những serviceId bị xóa
            val removedServiceIds = oldServiceIds.toSet() - newServiceIds.toSet()

            val oldRegisterServiceMap = oldRegisterServices.associateBy { it.serviceId!! }

            removedServiceIds.forEach { oldServiceId ->
                if (oldRegisterServiceMap[oldServiceId]?.feeStatus == FeeStatus.PAID)
                    throw OperationException(
                        "remove.PrescribedService",
                        "Không thể xóa dịch vụ vì đã thanh toán"
                    )
            }

//                Cho phép xóa đối với trường hợp dịch vụ chưa được thu tiền:
//                Nếu phiếu chỉ định chỉ có 1 dịch vụ → khi xóa dịch vụ thì đồng thời xóa luôn phiếu chỉ định.

            removedServiceIds.forEach { oldServiceId ->
                oldRegisterServiceMap[oldServiceId]?.let {
                    if (oldRegisterServiceMap[oldServiceId]?.feeStatus == FeeStatus.UNPAID) {
                        softDeleteById(it.id)
                        val registerOrderId = it.registerOrderId!!
                        val count =
                            registerServiceRepository.countAllByRegisterOrderId(registerOrderId)
                        if (count == 0L)
                            registerOrderService.softDeleteAllById(registerOrderId)
                    }
                }
            }

//            Trường hợp thêm dịch vụ:
//            tạo phiếu chỉ định mới cho các dịch vụ mới đó
//            Không được thêm cùng 1 dịch vụ mà dịch vụ đó đang có trạng thái tạo mới/chờ thực hiện
            //TODO: check trạng thái tạo mới/chờ thực hiện
            val addedServiceIds = newServiceIds.toSet() - oldServiceIds.toSet()


            newPrescribedServices.addAll(
                prescribedServices.filter { it.serviceId in addedServiceIds }
            )

        } else {
            newPrescribedServices.addAll(prescribedServices)
        }

        if (newPrescribedServices.isEmpty()) {
            return registerServiceRepository.findByRegisterIdAndExamIdAndIsDeletedFalseAndIsActiveTrue(
                registerId,
                examId
            )
        }

        // TAO PHIEU CHI DINH & TACH PHIEU KHI CO DICH VU GUI NGOAI

        //  ServiceGroupCode | Service Name | isOutService  |
        //  XNSH             | GLU          |true           |
        //  XNSH             | URC          |false          |
        //  XNSH            | ALT           |true          |
        //  XNSH             | AXLT         |false          |
        //
        val siteId = requestUtils.getSiteId()
        var registerOrders = newPrescribedServices.groupBy { serviceMap[it.serviceId]!!.isOutService }
            .map { (isOutService, group) ->
                val prescribedServiceGroupMap = group.groupBy { serviceMap[it.serviceId]!!.serviceGroupId }
                prescribedServiceGroupMap.keys.map { serviceGroupId ->
                    val first = prescribedServiceGroupMap[serviceGroupId]!!.first()
                    RegisterOrderEntity().apply {
                        this@apply.isOutService = isOutService
                        modelMapper.map(first, this)
                        this@apply.serviceGroupId = serviceGroupId
                        this@apply.siteId = siteId
                        regNum = register.code
                        patientId = register.patientId
                        this@apply.registerId = register.id
                        this@apply.examId = examId

                        registerOrderNumber = registerOrderService.generateServiceDocNum(
                            serviceGroupCodeMap[serviceMap[first.serviceId]?.serviceGroupId] ?: "", register
                        )
                        serviceTypeId = serviceGroupMap[serviceMap[first.serviceId]?.serviceGroupId!!]?.typeId

                        //TODO: Tam thoi de la OUTPATIENT
                        Scope.OUTPATIENT.name

                        //TODO:Khi 2 dịch vụ cùng một nhóm dịch vụ nhưng khác nơi thực hiện thì chuyện gì sẽ xảy ra?
                        deptService = first.deptService

                        deptOrder = requestUtils.getDepartmentId()
                        userOrder = requestUtils.getEmployeeId()
                        status = RegisterOrderStatus.CREATED
                    }
                }
            }.flatMap { it }

        registerOrders = registerOrderService.saveAll(registerOrders)

        // MAP registerOrderId cho RegisterServices & SAVE RegisterServices
        val registerOrderByServiceGroupMap =
            registerOrders.associateBy { "${it.isOutService}${it.serviceGroupId}" }

        var registerServices = newPrescribedServices.map {
            modelMapper.map(it, this)
            val service =
                serviceMap[it.serviceId] ?: throw ValidationException(
                    "service.notFound",
                    "Không tìm thấy dịch vụ với id ${it.serviceId}"
                )
            val registerOrder =
                registerOrderByServiceGroupMap["${serviceMap[it.serviceId]?.isOutService}${serviceMap[it.serviceId]?.serviceGroupId}"]
                    ?: throw ValidationException(
                        "registerOrder.notFound",
                        "Không tìm thấy phiếu chỉ định cho nhóm dịch vụ"
                    )
            it.apply {
                this.registerId = register.id
                regNum = register.code
                patientId = register.patientId
                serviceGroupId = service.serviceGroupId
                registerOrderId = registerOrder.id
                registerOrderNumber = registerOrder.registerOrderNumber
                serviceTypeId = registerOrder.serviceTypeId
                deptService = registerOrder.deptService
                orderType = RegisterOrderType.BY_REGISTER

                userOrder = requestUtils.getEmployeeId()
                deptOrder = requestUtils.getDepartmentId()

                cost = if (it.isCombo == true) {
                    (it.price ?: BigDecimal.ZERO)
                        .multiply(BigDecimal.valueOf((it.quantity ?: 0).toLong()))
                        .plus(it.additionalFee ?: BigDecimal.ZERO)
                } else {
                    (it.comboPrice ?: BigDecimal.ZERO)
                        .multiply(BigDecimal.valueOf((it.quantity ?: 0).toLong()))
                        .plus(it.additionalFee ?: BigDecimal.ZERO)
                }

                this@apply.siteId = siteId
            }
        }

        registerServices = registerServiceRepository.saveAll(registerServices)

        registerServices.mapTo(mutableSetOf()) { it.registerOrderId }
            .forEach {
                registerOrderService.updateRegisterOrderStatus(it)
            }
        return registerServices
    }

    private fun softDeleteById(id: UUID?) {
        registerServiceRepository.softDeleteAllById(id)
    }

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<RegisterServiceEntity> {
        return registerServiceRepository.findAllByRegisterOrderIdAndIsDeletedFalseAndIsActiveTrue(registerOrderId)
    }

    fun findAllById(registerServiceIds: List<UUID>): List<RegisterServiceEntity> {
        return registerServiceRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(registerServiceIds)
    }

    fun getLstRSParaclinicalTest(
        serviceTypeCode: String?,
        request: RegisterServiceFunctionalTestRequest, pageable: Pageable,
    ): Page<RegisterServiceFunctionalTestResponse> {
        if (StringUtils.isBlank(request.registerCode)) {
            request.registerCode = null
        }
        if (StringUtils.isBlank(request.registerOrderNumber)) {
            request.registerOrderNumber = null
        }
        if (StringUtils.isBlank(request.patientName)) {
            request.patientName = null
        }
        request.statuses = listOf(
            RegisterServiceStatus.PENDING_EXECUTION.name,
            RegisterServiceStatus.EXECUTING.name,
            RegisterServiceStatus.PENDING_CONFIRMATION.name,
            RegisterServiceStatus.PENDING_RESULT.name
        )
        return registerServiceRepository.findAllRSParaclinicalTest(
            serviceTypeCode, request, RegisterServiceStatus.PENDING_EXECUTION.name, requestUtils.getSiteId()!!, pageable
        )
    }

    fun getPrice(registerServiceId: UUID): BigDecimal? {
        return registerServiceRepository.findById(registerServiceId)
            .orElse(null)
            ?.price
    }

    fun findInforRegisterServiceById(registerServiceId: UUID?): RegisterServiceCoordination {
        return registerServiceRepository.findInforRegisterServiceById(registerServiceId)
    }

    fun search(search: SearchRegisterServiceRequest, pageable: Pageable): Page<RegisterServiceProjection> {
        return when (search.searchSource) {
            SearchRegisterServiceRequest.SearchSource.SURGERY_PROCEDURE -> registerServiceRepository.searchSurgeryProcedure(
                search,
                RegisterServiceStatus.PENDING_EXECUTION.name,
                requestUtils.getSiteId()!!,
                pageable
            )

            null -> registerServiceRepository.search(search, requestUtils.getSiteId()!!, pageable)
        }

    }

    fun findByIdDetail(id: UUID): RegisterServiceProjection {
        return registerServiceRepository.findByIdDetail(id)
    }

    fun getByRegisterOrder(registerOrderId: UUID) = registerServiceRepository.findByRegisterOrder(
        registerOrderId
//        , arrayOf(
//            ClsServiceResultHeaderStatus.PENDING_RESULT.name,
//            ClsServiceResultHeaderStatus.COMPLETE.name
//        )
    )

    fun updateRegisterServiceWhenExecuteParaclinical(
        registerServiceId: UUID,
        registerServiceStatus: RegisterServiceStatus?,
        userService: UUID?,
        deptService: UUID?,
        isFilm: Boolean,
    ): RegisterServiceEntity? {
        return try {
            val entity = registerServiceRepository.findById(registerServiceId).orElse(null)

//            if (registerServiceStatus === RegisterServiceStatus.EXECUTING) {
//                val flagCheckIsPacs = registerServiceRepository.getIsPacsByRegisterServiceId(registerServiceId)
//                if (flagCheckIsPacs) {
//                    createOrderToPacs(entity)
//                }
//            }
            entity?.let {
                it.status = registerServiceStatus
                it.userService = userService
                it.deptService = deptService ?: requestUtils.getDepartmentId()
                it.isFilm = isFilm
                if (registerServiceStatus == RegisterServiceStatus.EXECUTING && it.startTime == null) {
                    it.startTime = LocalDateTime.now()
                }

                registerServiceRepository.save(it)
            }?.also {
                registerOrderService.updateRegisterOrderStatus(it.registerOrderId)
            }

        } catch (e: Exception) {
            logger.error("Error updating register services after paraclinical tests: ${e.message}", e)
            throw e
        }
    }

//    fun createOrUpdateOrderToPacs(item: RegisterServiceEntity, flagCheckCreateOrUpdate : Boolean) {
//        val patientInfo = patientRepository.findByIdGeneral(item.patientId!!)
//        val register =
//            registerRepository.findById(item.registerId!!).orElseThrow { RuntimeException("Patient not found") }
//        val sysService = registerServiceRepository.getServiceByRegisterServiceId(item.id!!)
//        val registerService = registerServiceRepository.findInforRegisterServiceById(item.id!!)
//
//        // Patient
//        val patient = Patient(
//            fullUrl = "$PACS_PATIENT/${patientInfo.getCode()}",
//            resource = PatientResource(
//                id = patientInfo.getCode(),
//                identifier = mutableListOf(
//                    Identifier(system = PACS_PATIENT_ID, value = patientInfo.getCode()),
//                    Identifier(system = PACS_CCCD, value = patientInfo.getIdNum() ?: ""),
//                    Identifier(system = PACS_MSCS, value = ""),
//                    Identifier(
//                        system = PACS_BHYT,
//                        value = "",
//                        effectiveDate = "",
//                        expirationDate = ""
//                    )
//                ),
//                name = mutableListOf(
//                    Name(use = PACS_OFFICIAL, text = patientInfo.getFullName())
//                ),
//                telecom = mutableListOf(
//                    Telecom(system = PACS_PHONE, value = patientInfo.getPhoneNumber())
//                ),
//                gender = if (patientInfo.getGender() == "Nam") "Male" else "Female",
//                birthDate = patientInfo.getDateOfBirth()?.format(DateTimeFormatter.ISO_DATE) ?: "",
//                deceasedBoolean = false,
//                address = mutableListOf(
//                    Address(
//                        use = PACS_ADDRESS_HOME,
//                        line = patientInfo.getFullAddress()?.let { listOf(it) },
//                        city = patientInfo.getCityName(),
//                        district = patientInfo.getWardName(),
//                        country = patientInfo.getNationalName()
//                    )
//                )
//            )
//        )
//
//        // Encounter
//        val encounter = Encounter(
//            fullUrl = "$PACS_ENCOUNTER/${register.code}",
//            resource = EncounterResource(
//                id = register.code,
//                identifier = mutableListOf(
//                    Identifier(value = register.code)
//                ),
//                status = PACS_STATUS_IN_PROGRESS,
//                klass = ClassEncounter(
//                    system = "",
//                    code = "",
//                    display = ""
//                ),
//                period = Period(
//                    start = register.registerDate
//                        ?.atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
//                        ?.toOffsetDateTime()
//                        ?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")),
//                ),
//                location = mutableListOf(
//                    EncounterLocation(
//                        location = Reference(reference = "")
//                    )
//                )
//            )
//        )
//
//        // Service Request
//        val serviceRequest = ServiceRequest(
//            fullUrl = "$PACS_SERVICE_REQUEST/${item.pacsCode}",
//            resource = ServiceRequestResource(
//                id = item.pacsCode,
//                status = PACS_STATUS_ACTIVE,
//                intent = PACS_INTENT_ORDER,
//                priority = PACS_PRIORITY_ROUTINE,
//                code = CodeAbleConcept(
//                    coding = mutableListOf(
//                        Coding(system = PACS_LOCAL, code = item.pacsCode)
//                    ),
//                    text = sysService.getName()
//                ),
//                subject = Reference(reference = patient.fullUrl),
//                authoredOn = register.registerDate
//                    ?.atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
//                    ?.toOffsetDateTime()
//                    ?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")),
//                requester = Reference(reference = "$PACS_PRACTITIONER/${registerService.userOrderCode}"),
//                reasonCode = mutableListOf(
//                    ReasonCode(text = registerService.examPrescriptionNote ?: "")
//                ),
//                locationReference = mutableListOf(
//                    LocationReference(
//                        identifier = Identifier(
//                            system = "",
//                            value = registerService.departmentCode
//                        ),
//                        display = registerService.departmentName
//                    )
//                ),
//                note = mutableListOf(
//                    Note(
//                        extension = mutableListOf(
//                            Extension(
//                                valueCodeableConcept = CodeAbleConcept(
//                                    coding = mutableListOf(
//                                        Coding(code = PACS_NUMBER)
//                                    ),
//                                    text = item.pacsCode
//                                )
//                            )
//                        )
//                    )
//                )
//            )
//        )
//
//        // Imaging Study
//        val imagingStudy = ImagingStudy(
//            fullUrl = "$PACS_IMAGING_STUDY/${item.pacsCode}",
//            resource = ImagingStudyResource(
//                resourceType = PACS_IMAGING_STUDY,
//                id = item.pacsCode,
//                identifier = mutableListOf(
//                    Identifier(system = PACS_HIS, value = item.pacsCode)
//                ),
//                status = PACS_STATUS_IN_PROGRESS,
//                modality = mutableListOf(
//                    Modality(system = PACS_LOCAL, code = "MR")
//                ),
//                subject = Reference(reference = patient.fullUrl),
//                basedOn = mutableListOf(
//                    Reference(reference = serviceRequest.fullUrl)
//                )
//            )
//        )
//
//        // Practitioner
//        val practitioner = Practitioner(
//            fullUrl = "$PACS_PRACTITIONER/${registerService.userOrderCode}",
//            resource = PractitionerResource(
//                id = registerService.userOrderCode,
//                identifier = mutableListOf(
//                    Identifier(
//                        system = "",
//                        value = registerService.userOrderCode
//                    )
//                ),
//                name = mutableListOf(
//                    Name(use = PACS_OFFICIAL, text = registerService.userOrder)
//                )
//            )
//        )
//
//        val orderRequest = OrderRequest(
//            id = item.pacsCode.toString(),
//            entry = mutableListOf(patient, encounter, serviceRequest, imagingStudy, practitioner)
//        )
//
//        val sitePacsCode = requestUtils.getSiteId()
//            ?.let { adminClient.getSitePacsCodeBySiteId(it).data }
//            ?: throw IllegalArgumentException("Không tìm thấy mã PACS site")
//
//        if(flagCheckCreateOrUpdate) {
//            pacsFeignClient.createOrder(sitePacsCode, orderRequest)
//        } else {
//            pacsFeignClient.updateOrder(sitePacsCode, registerService.pacsCode!!, orderRequest)
//        }
//    }

    fun createOrderToPacs(item: RegisterServiceEntity) {
        try {
            val orderRequest = buildOrderRequest(item)
            val sitePacsCode = getSitePacsCode()

            try {
                pacsFeignClient.createOrder(sitePacsCode, orderRequest)
            } catch (ex: Exception) {
                logger.warn("Push PACS failed, retrying... registerServiceId=${item.id}", ex)
                try {
                    pacsFeignClient.createOrder(sitePacsCode, orderRequest)
                } catch (retryEx: Exception) {
                    logger.error("Push PACS failed after retry registerServiceId=${item.id}", retryEx)
                }
            }
        } catch (ex: Exception) {
            logger.error("Failed to build order to PACS registerServiceId=${item.id}", ex)
        }
    }

    fun updateOrderToPacs(item: RegisterServiceEntity) {
        val orderRequest = buildOrderRequest(item)
        val sitePacsCode = getSitePacsCode()

        val registerService = registerServiceRepository.findInforRegisterServiceById(item.id!!)
        pacsFeignClient.updateOrder(sitePacsCode, registerService.pacsCode!!, orderRequest)
    }

    private fun buildOrderRequest(item: RegisterServiceEntity): OrderRequest {
        val patientInfo = patientRepository.findByIdGeneral(item.patientId!!)
        val register = registerRepository.findById(item.registerId!!)
            .orElseThrow { RuntimeException("Không tìm thấy hồ sơ tiếp nhận") }
        val sysService = registerServiceRepository.getServiceByRegisterServiceId(item.id!!)
        val registerService = registerServiceRepository.findInforRegisterServiceById(item.id!!)
        val machineGroupCode = item.serviceId?.let { adminClient.getMachineGroupCodeByServiceId(it).data }
        val patient = Patient(
            fullUrl = "$PACS_PATIENT/${patientInfo.getCode()}",
            resource = PatientResource(
                id = patientInfo.getCode(),
                identifier = mutableListOf(
                    Identifier(system = PACS_PATIENT_ID, value = patientInfo.getCode()),
                    Identifier(system = PACS_CCCD, value = patientInfo.getIdNum() ?: ""),
                    Identifier(system = PACS_MSCS, value = ""),
                    Identifier(system = PACS_BHYT, value = "", effectiveDate = "", expirationDate = "")
                ),
                name = mutableListOf(Name(use = PACS_OFFICIAL, text = patientInfo.getFullName())),
                telecom = mutableListOf(Telecom(system = PACS_PHONE, value = patientInfo.getPhoneNumber())),
                gender = if (patientInfo.getGender() == "Nam") "Male" else "Female",
                birthDate = patientInfo.getDateOfBirth()?.format(DateTimeFormatter.ISO_DATE) ?: "",
                deceasedBoolean = false,
                address = mutableListOf(
                    Address(
                        use = PACS_ADDRESS_HOME,
                        line = patientInfo.getFullAddress()?.let { listOf(it) },
                        city = patientInfo.getCityName(),
                        district = patientInfo.getWardName(),
                        country = patientInfo.getNationalName()
                    )
                )
            )
        )

        val encounter = Encounter(
            fullUrl = "$PACS_ENCOUNTER/${register.code}",
            resource = EncounterResource(
                id = register.code,
                identifier = mutableListOf(Identifier(value = register.code)),
                status = PACS_STATUS_IN_PROGRESS,
                klass = ClassEncounter(system = "", code = "", display = ""),
                period = Period(
                    start = register.registerDate
                        ?.atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                        ?.toOffsetDateTime()
                        ?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"))
                ),
                location = mutableListOf(EncounterLocation(location = Reference(reference = "")))
            )
        )

        val serviceRequest = ServiceRequest(
            fullUrl = "$PACS_SERVICE_REQUEST/${item.pacsCode}",
            resource = ServiceRequestResource(
                id = item.pacsCode,
                status = PACS_STATUS_ACTIVE,
                intent = PACS_INTENT_ORDER,
                priority = PACS_PRIORITY_ROUTINE,
                code = CodeAbleConcept(
                    coding = mutableListOf(Coding(system = PACS_LOCAL, code = sysService.getCode())),
                    text = sysService.getName()
                ),
                subject = Reference(reference = patient.fullUrl),
                authoredOn = register.registerDate
                    ?.atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                    ?.toOffsetDateTime()
                    ?.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")),
                requester = Reference(reference = "$PACS_PRACTITIONER/${registerService.userOrderCode}"),
                reasonCode = mutableListOf(ReasonCode(text = registerService.examPrescriptionNote ?: "")),
                locationReference = mutableListOf(
                    LocationReference(
                        identifier = Identifier(system = "", value = registerService.departmentCode),
                        display = registerService.departmentName
                    )
                ),
                note = mutableListOf(
                    Note(
                        extension = mutableListOf(
                            Extension(
                                valueCodeableConcept = CodeAbleConcept(
                                    coding = mutableListOf(Coding(code = PACS_NUMBER)),
                                    text = item.pacsCode
                                )
                            )
                        )
                    )
                )
            )
        )

        val imagingStudy = ImagingStudy(
            fullUrl = "$PACS_IMAGING_STUDY/${item.pacsCode}",
            resource = ImagingStudyResource(
                resourceType = PACS_IMAGING_STUDY,
                id = item.pacsCode,
                identifier = mutableListOf(Identifier(system = PACS_HIS, value = item.pacsCode)),
                status = PACS_STATUS_IN_PROGRESS,
//                modality = mutableListOf(Modality(system = PACS_LOCAL, code = "MR")),
                modality = mutableListOf(Modality(system = PACS_LOCAL, code = machineGroupCode)),
                subject = Reference(reference = patient.fullUrl),
                basedOn = mutableListOf(Reference(reference = serviceRequest.fullUrl))
            )
        )

        val practitioner = Practitioner(
            fullUrl = "$PACS_PRACTITIONER/${registerService.userOrderCode}",
            resource = PractitionerResource(
                id = registerService.userOrderCode,
                identifier = mutableListOf(Identifier(system = "", value = registerService.userOrderCode)),
                name = mutableListOf(Name(use = PACS_OFFICIAL, text = registerService.userOrder))
            )
        )

        return OrderRequest(
            id = item.pacsCode.toString(),
            entry = mutableListOf(patient, encounter, serviceRequest, imagingStudy, practitioner)
        )
    }

    fun createRegisterOrder(
        registerServiceInfo: RegisterServiceInformation,
        registerEntity: RegisterEntity,
        exam: ExamEntity?,
    ): RegisterOrderEntity {
        //Ktra serviceId

        return registerOrderService.createRegisterOrder(registerServiceInfo, registerEntity, exam)

    }

    fun createRegisterService(
        registerServiceInfo: RegisterServiceInformation,
        registerEntity: RegisterEntity,
        registerOrder: RegisterOrderEntity,
        exam: ExamEntity?,
        noFee: Boolean,
    ): RegisterServiceEntity {
        val areaIdFeign = registerServiceInfo.deptService?.let { deptId ->
            adminClient.getByTableNameAndId<LinkedHashMap<String, Any>>(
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

        val serviceId = registerServiceInfo.serviceId
        val flagCheckToPacs = serviceId?.let {
            adminClient.checkServiceToPacs(it).data
        }

        val registerServiceEntity = RegisterServiceEntity(
            regNum = registerEntity.code,
            patientId = registerEntity.patientId,
            registerId = registerEntity.id,
//            examId = exam?.id,
            registerOrderNumber = registerOrder.registerOrderNumber,
            registerOrderId = registerOrder.id,
            orderType = RegisterOrderType.BY_REGISTER,
            serviceTypeId = registerOrder.serviceTypeId,
            serviceGroupId = registerOrder.serviceGroupId,
            serviceId = registerServiceInfo.serviceId,
            typePriceId = if (registerServiceInfo.isCombo != true) registerServiceInfo.priceTypeId else null,
            priceId = registerServiceInfo.priceId,
            price = if (registerServiceInfo.isCombo != true) registerServiceInfo.price else null,
            quantity = registerServiceInfo.quantity?.toInt(),
            isCombo = registerServiceInfo.isCombo ?: false,
            comboId = registerServiceInfo.comboId,
            comboPrice = if (registerServiceInfo.isCombo == true) registerServiceInfo.price else null,
            deptOrder = registerServiceInfo.deptOrder ?: requestUtils.getDepartmentId(),
            userOrder = registerServiceInfo.userOrder ?: requestUtils.getEmployeeId(),
            areaId = areaIdFeign,
            deptService = registerServiceInfo.deptService,
            userService = registerServiceInfo.userService,
            additionalFee = registerServiceInfo.additionalFee ?: BigDecimal.ZERO,
            source = RegisterServiceSource.REGISTER,
            isFilm = registerServiceInfo.isFilm,
            deptType = registerServiceInfo.deptType,
            pacsCode = if (flagCheckToPacs == true) generateCodeByTableNameAndDate() else null
        )

        registerServiceEntity.apply {
            if (noFee) {
                status = RegisterServiceStatus.PENDING_EXECUTION
                feeStatus = FeeStatus.UNPAID
                isPayBefore = false
                registerOrder.status = RegisterOrderStatus.PENDING
            } else {
                status = RegisterServiceStatus.CREATED
                feeStatus = FeeStatus.UNPAID
                isPayBefore = true
            }
        }
        registerServiceRepository.save(registerServiceEntity)
        registerOrderService.updateRegisterOrderStatus(registerServiceEntity.registerOrderId)

        //tạo sang pacs
        if (!registerServiceEntity.isPayBefore!! && flagCheckToPacs == true) {

            // Gửi log bất đồng bộ trong executor riêng để không block luồng chính
            logExecutor.execute {
                try {
                    createOrderToPacs(registerServiceEntity)
                } catch (ex: Exception) {
                    // Catch tất cả exception để không ảnh hưởng đến luồng chính
                    logger.error(
                        "Create order to Pacs error ",
                        ex
                    )
                }
            }
        }

        return registerServiceEntity
    }

    fun updateRegisterOrder(
        registerServiceInfo: RegisterServiceInformation,
        registerEntity: RegisterEntity,
        exam: ExamEntity?,
    ): RegisterOrderEntity {
        return registerOrderService.updateRegisterOrder(registerServiceInfo, registerEntity, exam)
    }

    fun deleteAllRegisterOrderByRegisterId(registerId: UUID) {
        return registerOrderService.deleteAllByRegisterId(registerId)
    }

    fun updateRegisterService(
        registerServiceInfo: RegisterServiceInformation,
        registerEntity: RegisterEntity,
        registerOrder: RegisterOrderEntity,
        exam: ExamEntity?,
        noFee: Boolean,
    ): RegisterServiceEntity {
        return createRegisterService(
            registerServiceInfo,
            registerEntity,
            registerOrder,
            exam,
            noFee
        )
    }

//    fun deleteAllRegisterServiceByRegisterId(registerId: UUID) {
//        registerServiceRepository.findAllByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId = registerId)
//            .forEach {
//                it.isDeleted = true
//                registerServiceRepository.save(it)
//            }
//    }

    fun deleteAllByIds(ids: List<UUID>): List<RegisterServiceEntity> {
        if (ids.isEmpty()) {
            return emptyList()
        }

        val registerServices = registerServiceRepository.getAllByIdInAndIsDeletedFalse(ids).map {
            it.isDeleted = true
            it
        }
        val lstRSDeletedInPacs = registerServices.filter { !it.pacsCode.isNullOrBlank() }
        lstRSDeletedInPacs.forEach {
            if (it.isPayBefore == false || it.feeStatus == FeeStatus.PAID) {
                deletedOrderInPacs(it.pacsCode!!)
            }
        }
        return saveAll(registerServices)
    }

    fun deleteAllRegisterServiceByRegisterId(registerId: UUID): List<RegisterServiceEntity> {
        val lstRegisterService =
            registerServiceRepository.findAllByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId = registerId)

        lstRegisterService.forEach {
            it.isDeleted = true
            registerServiceRepository.save(it)
        }

        // xóa dvu đẩy sang pacs
        val lstRSDeletedInPacs = lstRegisterService.filter { !it.pacsCode.isNullOrBlank() }
        lstRSDeletedInPacs.forEach {
            if (it.isPayBefore == false || it.feeStatus == FeeStatus.PAID) {
                deletedOrderInPacs(it.pacsCode!!)
            }
        }
        return lstRegisterService
    }

    // xóa dvu đẩy sang pacs
    fun deletedOrderInPacs(pacsCode: String) {
        val sitePacsCode = getSitePacsCode()
        pacsFeignClient.deleteOrder(sitePacsCode, pacsCode)
    }

    fun getSitePacsCode(): String {
        val sitePacsCode = requestUtils.getSiteId()
            ?.let { adminClient.getSitePacsCodeBySiteId(it).data }
            ?: throw IllegalArgumentException("Không tìm thấy mã PACS site")
        return sitePacsCode
    }

    fun updateStatusRegisterServiceWhenCancelParaclinical(
        registerServiceId: UUID, registerServiceStatus: RegisterServiceStatus,
    ): RegisterServiceEntity? {
        return try {

            val entity = registerServiceRepository.findById(registerServiceId).orElse(null)

            val newRegisterServiceStatus = when (registerServiceStatus) {
                RegisterServiceStatus.EXECUTING -> RegisterServiceStatus.PENDING_EXECUTION
                RegisterServiceStatus.PENDING_RESULT -> RegisterServiceStatus.PENDING_CONFIRMATION
                else -> null
            }
            entity?.let {
                it.status = newRegisterServiceStatus
                registerServiceRepository.save(it)
            }?.also {
                registerOrderService.updateRegisterOrderStatus(it.registerOrderId)
            }
        } catch (e: Exception) {
            logger.error("Error updating status register services after paraclinical tests: ${e.message}", e)
            throw e
        }
    }

    fun getAllUnregisteredConsumableRegisterServices(
        search: SearchRegisterServiceRequest,
        pageable: Pageable,
    ): Page<UnregisteredConsumableRegisterServices> {
        return registerServiceRepository.getAllUnregisteredConsumableRegisterServices(search, pageable)
    }

    fun searchOtherMedicalServiceOrdersList(search: SearchOtherMedicalServiceOrdersListRequest, pageable: Pageable):
            Page<OtherMedicalServiceOrdersListProjection> {
        return registerServiceRepository.searchOtherMedicalServiceOrdersList(requestUtils.getSiteId(), search, pageable)
    }

    fun updateOtherMedicalServiceOrdersListStatus(
        statusOtherMedicalServiceOrdersListRequest: StatusOtherMedicalServiceOrdersListRequest,
    ) {
        val registerServiceId = statusOtherMedicalServiceOrdersListRequest.registerServiceId
            ?: throw ValidationException(
                "registerServiceId.notFound",
                "registerServiceId không được null"
            )

        val registerServiceUpdate = registerServiceRepository.findById(registerServiceId)
            .orElseThrow {
                ValidationException(
                    "registerService.notFound",
                    "Không tìm thấy dịch vụ chỉ định"
                )
            }

        updateOtherMedicalServiceOrdersListStatusProcess(
            registerServiceUpdate.status,
            registerServiceUpdate.feeStatus,
            registerServiceUpdate.confirmAt,
            registerServiceUpdate
        )
    }

    fun updateOtherMedicalServiceOrdersListStatusProcess(
        oldStatus: RegisterServiceStatus?,
        oldFeeStatus: FeeStatus?,
        oldConfirmDate: LocalDateTime?,
        registerServiceUpdate: RegisterServiceEntity,
    ) {
        if (oldFeeStatus != FeeStatus.PAID) {
            throw ValidationException("oldFeeStatus.notFound", "Trạng thái thanh toán không có")
        }

        if (oldStatus == RegisterServiceStatus.EXECUTED
            && oldConfirmDate != null
            && LocalDate.now().isAfter(oldConfirmDate.toLocalDate())
        ) {
            throw ValidationException("oldConfirmDate.notFound", "Quá ngày hủy hoàn thành")
        }
        if (oldStatus == null) {
            throw ValidationException("oldStatus.invalid", "Trạng thái thực hiện không hợp lệ")
        }

        val newStatus = when (oldStatus) {
            RegisterServiceStatus.EXECUTING -> RegisterServiceStatus.EXECUTED
            RegisterServiceStatus.EXECUTED -> RegisterServiceStatus.EXECUTING
            else -> RegisterServiceStatus.EXECUTED
        }

        updateExecutingStatus(newStatus, oldStatus, registerServiceUpdate)
    }

    fun updateExecutingStatus(
        newStatus: RegisterServiceStatus,
        oldStatus: RegisterServiceStatus,
        registerServiceUpdate: RegisterServiceEntity,
    ) {
        registerServiceUpdate.apply {
            status = newStatus
            if (RegisterServiceStatus.EXECUTING == oldStatus) {
                confirmAt = LocalDateTime.now()
                userConfirm = requestUtils.getEmployeeId()
            } else if (RegisterServiceStatus.EXECUTED == oldStatus) {
                confirmAt = null
                userConfirm = null
            }
        }
        registerServiceRepository.save(registerServiceUpdate)
            .also {
                registerOrderService.updateRegisterOrderStatus(it.registerOrderId)
            }
    }

    fun exportOtherMedicalServiceOrdersList(
        search: SearchOtherMedicalServiceOrdersListRequest,
    ): ByteArray {
        val result = searchOtherMedicalServiceOrdersList(search, Pageable.unpaged()).content

        val dtoList = result.map { p ->
            OtherMedicalServiceOrdersListDTO(
                registerServiceId = p.getRegisterServiceId(),
                registerCode = p.getRegisterCode(),
                patientFullName = p.getPatientFullName(),
                genderName = p.getGenderName(),
                registerTypeName = p.getRegisterTypeName(),
                resourceVisitName = p.getResourceVisitName(),
                phoneNumber = p.getPhoneNumber(),
                serviceName = p.getServiceName(),
                registerOrderNumber = p.getRegisterOrderNumber(),
                empUserOrderName = p.getEmpUserOrderName(),
                registerServiceCreateAt = p.getRegisterServiceCreateAt(),
                registerServiceStatus = p.getRegisterServiceStatus(),
                registerServiceFeeStatus = p.getRegisterServiceFeeStatus(),
                feeNumber = p.getFeeNumber(),
                feeId = p.getFeeId(),
                confirmAt = p.getConfirmAt(),
                userConfirmName = p.getUserConfirmName(),
                registerId = p.getRegisterId(),
                serviceComboCustomerId = p.getServiceComboCustomerId()
            )
        }

        val map = mutableMapOf<String, Any?>(
            "data" to dtoList
        )

        return ExcelExporter.exportExcel(
            "other-medical-service-orders-list.xlsx",
            map
        )
    }

    fun updateStatusRegisterServiceWhenCancelPayment(
        lstIdRegisterService: List<UUID?>,
    ): List<RegisterServiceEntity?> {
        try {

            val lstRegisterService = registerServiceRepository.findAllById(lstIdRegisterService)
            val updatedEntities = lstRegisterService.map { registerService ->
                registerService.apply {
                    status = RegisterServiceStatus.CREATED
                    feeStatus = FeeStatus.UNPAID
                }

            }

            registerServiceRepository.saveAll(updatedEntities)

            //sau khi hủy thanh toán thì xóa những dịch vụ yêu cầu thanh toán trước bên pacs,
            //những dvu thanh toán sau tạm thời vẫn để bên pacs k nếu xóa lúc thanh toán đẩy sang pacs sẽ sót những dịch vụ này không dược đẩy sang pacs
            val serviceIds = updatedEntities.mapNotNull { it.serviceId }
            val lstRegisterServiceIsPacs = registerServiceRepository.getLstRegisterServiceIsPacs(serviceIds)
            if (lstRegisterServiceIsPacs.isNotEmpty()) {
                lstRegisterServiceIsPacs.forEach { item ->
                    // xử lý từng item
                    deletedOrderInPacs(item.pacsCode!!)
                }
            }
            lstRegisterService.mapTo(mutableSetOf()) { it.registerOrderId }
                .forEach {
                    registerOrderService.updateRegisterOrderStatus(it)
                }
            return updatedEntities

        } catch (e: Exception) {
            logger.error("Error updating status register services after paraclinical tests: ${e.message}", e)
            throw e
        }
    }

    fun updateRegisterOrderRequest(updateRegisterOrderRequest: UpdateRegisterOrderRequest) {
        val registerOrderId = updateRegisterOrderRequest.registerOrderId
            ?: throw NotFoundException("registerOrder.registerOrderId", "registerOrderId không được null")

        val registerOrder = registerOrderRepository.findById(registerOrderId)
            .orElseThrow {
                NotFoundException(
                    "registerOrder.registerOrderId",
                    "Không tìm thấy phiếu chỉ định với id $registerOrderId"
                )
            }

        if (updateRegisterOrderRequest.userAdditional == null) {
            throw NotFoundException("updateRegisterOrderRequest.userAdditional", "userAdditional không được null")
        }
//        if (updateRegisterOrderRequest.specialityAdditional == null) {
//            throw NotFoundException(
//                "updateRegisterOrderRequest.specialityAdditional",
//                "specialityAdditional cannot be null"
//            )
//        }

        registerOrder.userAdditional = updateRegisterOrderRequest.userAdditional
        registerOrder.specialityAdditional = updateRegisterOrderRequest.specialityAdditional

        registerOrderRepository.save(registerOrder)
    }

    fun updateRegisterServiceStatus(registerServiceId: UUID, status: RegisterServiceStatus) {
        val registerService = findById(registerServiceId)
        if (status == RegisterServiceStatus.EXECUTED) {
            registerService.status = RegisterServiceStatus.EXECUTED
            registerOrderService.updateRegisterOrderStatus(
                registerService.registerOrderId!!, RegisterOrderStatus.EXECUTED
            )
            return
        }
        registerService.status = status
    }

    fun changeStatusRegisterService(
        id: UUID,
        status: RegisterServiceStatus,
        startTime: LocalDateTime?,
        setStartTime: Boolean,
    ): RegisterServiceEntity {
        return findById(id).apply {
            if (setStartTime) {
                this.startTime = startTime
            }
            this.status = status
            registerServiceRepository.save(this).also {
                registerOrderService.updateRegisterOrderStatus(it.registerOrderId)

            }

        }
    }

    fun patchValue(id: UUID, data: Map<String, Any?>): RegisterServiceEntity {
        val entity = findById(id)
        entity.patchValue(data)
        return registerServiceRepository.save(entity).also {
            registerOrderService.updateRegisterOrderStatus(it.registerOrderId)
        }
    }

    fun updateIsPayBeforeMultipleRegisterService(
        lstRegisterServiceId: List<UUID?>,
    ): List<RegisterServiceEntity>? {
        return try {
            val lstRegisterService = registerServiceRepository.findAllById(lstRegisterServiceId)
            val updatedEntities = lstRegisterService.map { registerService ->
                registerService.apply {
                    isPayBefore = false
                    status = RegisterServiceStatus.PENDING_EXECUTION
                }
            }
            lstRegisterService.mapTo(mutableSetOf()) { it.registerOrderId }
                .forEach {
                    registerOrderService.updateRegisterOrderStatus(it)
                }
            registerServiceRepository.saveAll(updatedEntities)
        } catch (e: Exception) {
            logger.error("Error updating is pay before register services: ${e.message}", e)
            throw e
        }
    }

    //Tao mã dịch vụ để gửi sang pacs
    fun generateCodeByTableNameAndDate(): String {
        val tableName = "pacs_generate_seq"
        val sysDate = LocalDate.now()
        val date = sysDate.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq = getByTableNameAndDate(tableName, sysDate)

        val current = seq.currentSeq.toString().padStart(4, '0')
        savePacsGenerateSeq(seq.apply { seq.currentSeq++ })
        return "$date$current"
    }

    fun savePacsGenerateSeq(pacsGenerateSeq: PacsGenerateSeq): PacsGenerateSeq {
        return pacsRepository.save(pacsGenerateSeq)
    }

    fun getByTableNameAndDate(tableName: String, date: LocalDate): PacsGenerateSeq {
        return pacsRepository.findFirstByTableNameAndDate(tableName, date)
            ?: pacsRepository.save(
                PacsGenerateSeq(
                    id = null,
                    tableName = tableName,
                    currentSeq = 1,
                    date = date
                )
            )
    }

    fun previewResult(pacsCode: String): String {
        return "$pacsRisIp/ris/hisPreview?serviceID=$pacsCode"
    }

    fun previewImage(pacsCode: String): String {
        return "$pacsRisIp/ris/his/viewer?serviceID=$pacsCode"
    }

    fun getAllPrescribedServiceByRegisterOrderId(registerOrderId: UUID): List<PrescribedServiceProjection> {
        return registerServiceRepository.findAllPrescribedServiceByRegisterOrderId(
            registerOrderId,
            RegisterServiceStatus.PENDING_EXECUTION.name
        )
    }

    fun getLstRSRequestCancel(
        request: RegisterServiceRequestCancel, pageable: Pageable,
    ): List<RegisterServiceRequestCancelRes> {
        request.apply {
            siteId = requestUtils.getSiteId()
        }
        return registerServiceRepository.getLstRSRequestCancel(request, pageable)
    }

    fun getAllByIds(ids: List<UUID>): MutableList<RegisterServiceEntity> {
        return registerServiceRepository.getAllByIdIn(ids)
    }

    fun exportJdbcStreaming(
        searchModel: SearchRegisterServiceRequest,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->
            search(searchModel, PageRequest.of(page, size))
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/medical-history-lookup-prescribed-service-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "medical-history-lookup-prescribed-service-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportMedicalHistoryLookupPrescribedServiceDTO>()

            val sql = registerServiceRepository.buildExportSql(
                searchModel,
                RegisterServiceStatus.PENDING_EXECUTION.name,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportMedicalHistoryLookupPrescribedServiceDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportMedicalHistoryLookupPrescribedServiceDTO(
        index: Int,
        rs: ResultSet,
    ): ExportMedicalHistoryLookupPrescribedServiceDTO {

        val createdAt = rs.getTimestamp("createdAt")
        val serviceResultSignedAt = rs.getTimestamp("serviceResultSignedAt")
        val serviceResultStatus = rs.getString("serviceResultStatus")
        val feeStatus = rs.getString("feeStatus")

        return ExportMedicalHistoryLookupPrescribedServiceDTO(

            index = index,

            id = rs.getObject("id", UUID::class.java),
            regNum = rs.getString("regNum"),
            registerOrderNumber = rs.getString("registerOrderNumber"),
            serviceName = rs.getString("serviceName"),
            serviceResultStatusString = StatusLabelUtils.getClsServiceResultStatusLabel(serviceResultStatus),
            feeStatusString = StatusLabelUtils.getFeeStatusLabel(feeStatus),
            userOrderName = rs.getString("userOrderName"),
            createdAt = createdAt?.toLocalDateTime(),
            createdAtString = DateFormatUtil.formatDateTimeString(createdAt, "dd/MM/yyyy HH:mm"),
            serviceResultSignedAt = serviceResultSignedAt?.toLocalDateTime(),
            serviceResultSignedAtString = DateFormatUtil.formatDateTimeString(
                serviceResultSignedAt,
                "dd/MM/yyyy HH:mm"
            ),
            serviceResultSignedByName = rs.getString("serviceResultSignedByName"),
        )
    }

    fun exportJdbcStreamingCoordination(
        searchModel: RegisterServiceCoordinationRequest,
        response: HttpServletResponse,
    ) {

        EasyExcelUtil.validateAndGetFirstPage(
            pageSize = MIN_PAGE_SIZE_EXPORT
        ) { page, size ->

            val pageable = PageRequest.of(page, size)
            val list = getLstRSCoordination(searchModel, pageable)

            org.springframework.data.domain.PageImpl(
                list,
                pageable,
                list.size.toLong()
            )
        }

        val templateStream =
            FileUtils.loadExcelTemplate("/template/export/coordination-template.xlsx")

        HttpResponseUtil.prepareExcelDownloadWithUrlEncoding(
            response,
            "coordination-template.xlsx"
        )

        templateStream.use { template ->

            val ctx = EasyExcelUtil.openStreamingContextNoMemory(
                response.outputStream,
                template,
                "Sheet1"
            )

            val params = mutableListOf<Any>()
            val batchSize = BATCH_SIZE
            val buffer = mutableListOf<ExportRegisterServiceCoordinationDTO>()

            val sql = registerServiceRepository.buildExportSqlCoordination(
                searchModel,
                params
            )

            try {
                jdbcStreamingService.validateAndStream(
                    sql = sql,
                    fetchSize = MAX_PAGE_SIZE_EXPORT,
                    binder = { ps ->
                        params.forEachIndexed { index, value ->
                            ps.setObject(index + 1, value)
                        }
                    },
                    mapper = { index, rs -> mapToExportCoordinationDTO(index, rs) }
                ) { dto ->
                    buffer.add(dto)

                    if (buffer.size >= batchSize) {
                        ctx.fillRows(buffer)
                        buffer.clear()
                    }
                }
                if (buffer.isNotEmpty()) {
                    ctx.fillRows(buffer)
                }
            } finally {
                ctx.finish()
            }
        }
    }

    private fun mapToExportCoordinationDTO(
        index: Int,
        rs: ResultSet,
    ): ExportRegisterServiceCoordinationDTO {

        val registerDate = rs.getTimestamp("registerDate")
        val prioritize = rs.getBoolean("prioritize")

        return ExportRegisterServiceCoordinationDTO(

            index = index,

            registerCode = rs.getString("registerCode"),
            registerOrderNumber = rs.getString("registerOrderNumber"),
            customerName = rs.getString("customerName"),
            gender = rs.getString("gender"),
            age = rs.getLong("age"),
            serviceName = rs.getString("serviceName"),
            registerDate = registerDate?.toLocalDateTime(),
            registerDateString = DateFormatUtil.formatDateTimeString(registerDate, "dd/MM/yyyy HH:mm"),
            waitingTime = rs.getLong("waitingTime"),
            prioritizeString = if (prioritize) "Có" else "Không",

            )
    }

}