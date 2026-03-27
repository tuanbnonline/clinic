package vn.vietlife.outpatientservice.business.register.service

import org.modelmapper.ModelMapper
import org.springframework.context.event.EventListener
import org.springframework.data.jpa.domain.AbstractAuditable_.lastModifiedBy
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.outpatient.RegisterOrderPaymentStatus
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.outpatientservice.business.event.MoveRegisterOrderSendOutEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.examination.repository.ExamRepository
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterServiceInformation
import vn.vietlife.outpatientservice.business.register.dto.response.RegisterOrderResponse
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterOrderException
import vn.vietlife.outpatientservice.business.register.exception.RegisterOrderNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterOrderRepository
import vn.vietlife.outpatientservice.business.register.repository.RegisterServiceRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.datetime.DateTimeUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.AdminClient
import java.util.*

@Service
@Transactional
class RegisterOrderService(
    private val registerOrderRepository: RegisterOrderRepository,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
    private val registerServiceRepository: RegisterServiceRepository,
    private val modelMapper: ModelMapper,
    private val examRepository: ExamRepository,
) {
    fun findById(registerOrderId: UUID): RegisterOrderEntity {
        return registerOrderRepository.findById(registerOrderId).orElseThrow {
            NotFoundException(
                "registerOrder.notFound", "Không tìm thấy phiếu chỉ định cho số $registerOrderId"
            )
        }
    }

    fun findByRegisterOrderNumber(registerOrderNumber: String): RegisterOrderEntity {
        return registerOrderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            RegisterOrderNotFoundException(
                "registerOrder.notFound", "Không tìm thấy phiếu chỉ định cho số $registerOrderNumber"
            )
        }
    }

    //CẬP NHẬT LẠI PHIẾU CHỈ ĐỊNH (REGISTER ORDER) -> GỬI NGOÀI TRƯỜNG HỢP MÁY HỎNG
    // HOẶC LÝ DO GÌ ĐÓ KO THỰC HIỆN ĐƯỢC TRONG NOI BO
    @EventListener
    @Transactional
    fun onOutsourcedTestEventEvent(event: MoveRegisterOrderSendOutEvent) {
        val registerOrder = findByRegisterOrderNumber(event.registerOrderNumber)
        registerOrder.isOutService = true
    }

    @EventListener
    fun onRegisterOrderExecutedEvent(event: RegisterOrderExecutedEvent) {
        val registerOrder = findById(event.registerOrderId)
        registerOrder.status = RegisterOrderStatus.EXECUTED
    }

    fun save(registerOrder: RegisterOrderEntity): RegisterOrderEntity {
        return registerOrderRepository.save(registerOrder)
    }

    fun saveAll(registerOrders: List<RegisterOrderEntity>): List<RegisterOrderEntity> {
        return registerOrderRepository.saveAll(registerOrders)
    }

    fun generateServiceDocNum(serviceGroupCode: String, register: RegisterEntity): String {
        val dateCode = DateTimeUtils.formatDateTime(register.registerDate!!, DateTimeUtils.FormatType.GEN_CODE)
        val seq = seqGenerateTableService.getByTableRegisterOrder()
        val current = seq.currentSeq.toString().padStart(4, '0')
        val siteCode = requestUtils.getSiteCode() ?: ""
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "$siteCode.$serviceGroupCode.$dateCode.$current"
    }

    fun getRegisterOrderHistories(registerId: UUID) = registerOrderRepository.getRegisterOrderHistories(
        registerId, UserStatus.ACTIVE.name, CategoryGroupCode.SPECIALITY.code
    )

    fun softDeleteAllByRegisterIdAndExamId(registerId: UUID, examId: UUID) {
        registerOrderRepository.softDeleteAllByRegisterIdAndExamId(registerId, examId)
    }

    fun softDeleteAllByRegisterId(registerId: UUID) {
        registerOrderRepository.softDeleteAllByRegisterId(registerId)
    }

    fun softDeleteAllById(id: UUID) {
        registerOrderRepository.softDeleteAllById(id)
    }

    fun getTestRegisterOrders(registerId: UUID, examId: UUID) =
        registerOrderRepository.findTestRegisterOrders(registerId, examId)

    fun createRegisterOrder(
        registerServiceInfo: RegisterServiceInformation,
        registerEntity: RegisterEntity,
        exam: ExamEntity?,
    ): RegisterOrderEntity {
        val service = registerServiceInfo.serviceId?.let(adminClient::getServiceByIdDetail)
            ?.takeIf { it.status == HttpStatus.OK.value() }?.data
            ?: throw IllegalStateException("Không tìm thấy service hợp lệ cho id: ${registerServiceInfo.serviceId}")

        val baseOrder = {
            RegisterOrderEntity(
                regNum = registerEntity.code,
                patientId = registerEntity.patientId,
                registerId = registerEntity.id,
                examId = exam?.id,
                registerOrderNumber = generateServiceDocNum(service.serviceGroupCode!!, registerEntity),
                isOutService = service.isOutService,
                serviceTypeId = service.serviceTypeId,
                serviceGroupId = service.serviceGroupId,
                deptOrder = registerServiceInfo.deptOrder ?: requestUtils.getDepartmentId(),
                deptService = registerServiceInfo.deptService,
                userOrder = registerServiceInfo.userOrder ?: requestUtils.getEmployeeId(),
                status = RegisterOrderStatus.CREATED,
                scope = Scope.OUTPATIENT.name,
                paymentStatus = RegisterOrderPaymentStatus.UN_PAID
            )
        }

        // Trường hợp dịch vụ ngoài (out service) → luôn tạo mới
        if (service.isOutService == true) {
            return registerOrderRepository.save(baseOrder().apply {
                isOutService = true
            })
        }

        //Trường hợp dịch vụ loại khám bệnh -> luôn tạo mới
        if (examRepository.isMedicalExamService(serviceId = service.id)) {
            return registerOrderRepository.save(baseOrder())
        }

        val existingOrder = getRegisterOrderByRegisterIdAndServiceGroupIdAndServiceIdAndDeptService(
            registerId = registerEntity.id!!,
            serviceGroupId = registerServiceInfo.serviceGroupId!!,
            serviceId = registerServiceInfo.serviceId!!,
            isOutService = false,
            userOrder = registerServiceInfo.userOrder ?: requestUtils.getEmployeeId()!!,
            deptService = registerServiceInfo.deptService
        )

        // Nếu chưa có hoặc khác nhóm hoặc khác người chỉ định → tạo mới
        if (existingOrder == null || existingOrder.serviceGroupId != service.serviceGroupId) {
            return registerOrderRepository.save(baseOrder())
        }

        //  Nếu đã có và cùng nhóm → giữ nguyên
        return existingOrder
    }

    //Chi dung cho tiep nhan, tim register order da ton tai
    fun getRegisterOrderByRegisterIdAndServiceGroupIdAndServiceIdAndDeptService(
        registerId: UUID,
        serviceGroupId: UUID,
        serviceId: UUID,
        isOutService: Boolean = false,
        userOrder: UUID,
        deptService: UUID?,
    ): RegisterOrderEntity? {
        return registerOrderRepository.findFirstByRegisterIdAndServiceGroupIdAndIsOutServiceAndUserOrderAndDeptServiceAndIsDeleted(
            registerId = registerId,
            serviceGroupId = serviceGroupId,
            isOutService = isOutService,
            userOrder = userOrder,
            deptService = deptService,
        )
//        val registerService = registerServiceRepository.findByServiceIdAndRegisterId(
//            serviceId = serviceId,
//            registerId = registerId
//        )
//        return registerService?.let {
//            registerOrderRepository.findById(
//                it.registerOrderId!!
//            ).orElse(null)
//        }
    }

    fun updateRegisterOrder(
        registerServiceInfo: RegisterServiceInformation,
        registerEntity: RegisterEntity,
        exam: ExamEntity?,
    ): RegisterOrderEntity {
        return createRegisterOrder(
            registerServiceInfo = registerServiceInfo,
            registerEntity = registerEntity,
            exam = exam,
        )
    }

    fun deleteAllByRegisterId(registerId: UUID) {
        registerOrderRepository.getAllByRegisterIdAndIsDeleted(registerId = registerId).forEach {
            it.isDeleted = true
            registerOrderRepository.save(it)
        }
    }

    fun updateRegisterOrderStatus(registerOrderId: UUID, status: RegisterOrderStatus) {
        val registerOrder = findById(registerOrderId)
        if (status == RegisterOrderStatus.EXECUTED) {
            val isAllExecuted = registerServiceRepository.findAllByRegisterOrderId(registerOrderId)
                .all { it.status == RegisterServiceStatus.EXECUTED }
            if (isAllExecuted) {
                registerOrder.status = status
            }
            return
        }
        registerOrder.status = status
    }

    fun cancelRegisterOrder(registerOrderIds: List<UUID>): List<RegisterOrderEntity> {
        if (registerOrderIds.isEmpty()) {
            return listOf()
        }

        val registerOrders = registerOrderRepository.findAllById(registerOrderIds)
        val mapRegisterServices =
            registerServiceRepository.findByRegisterOrderIdInAndIsDeletedFalseAndIsActiveTrue(registerOrderIds)
                .groupBy { it.registerOrderId }

        registerOrders.forEach { registerOrder ->
            val registerServices = mapRegisterServices[registerOrder.id] ?: listOf()
            if (registerServices.any { registerService -> registerService.feeStatus === FeeStatus.PAID }) {
                throw RegisterOrderException(
                    "registerOrderServicePaid",
                    "Phiếu chỉ định ${registerOrder.registerOrderNumber} đã có dịch vụ được thanh toán."
                )
            }

            registerOrder.status = RegisterOrderStatus.CANCELED
        }

        return registerOrderRepository.saveAll(registerOrders)
    }

    fun updateRegisterOrderSendOut(registerOrderId: UUID) {
        val registerOrder = findById(registerOrderId)
        registerOrder.isOutService = true
    }

    fun splitRegisterOrder(registerServiceIds: List<UUID>): RegisterOrderResponse {
        val registerServices = registerServiceRepository.findAllById(registerServiceIds)
        val rsFirst = registerServices.first()
        val sameServiceGroup =
            registerServices.all { it.serviceGroupId == rsFirst.serviceGroupId && it.registerOrderId == rsFirst.registerOrderId }
        if (!sameServiceGroup) throw OperationException(
            "splitRegisterOrder", "Không thể tách phiếu chỉ định của các dịch vụ không cùng nhóm."
        )
        val ro = findById(rsFirst.registerOrderId!!)
        var newRO = RegisterOrderEntity()
        modelMapper.map(ro, newRO)
        newRO.apply {
            id = null
            createdAt = null
            createdBy = null
            lastUpdatedAt = null
            lastModifiedBy = null
            isOutService = true
        }
        newRO = registerOrderRepository.save(newRO)
        registerServices.forEach {
            it.extraRegisterOrderId = newRO.id
            it.status = RegisterServiceStatus.EXECUTING
        }
        registerServiceRepository.saveAll(registerServices)

        //Cf nghiệp vụ
        registerServices.mapTo(mutableSetOf()) { it.registerOrderId }
            .forEach {
                updateRegisterOrderStatus(it)
            }
        return modelMapper.map(newRO, RegisterOrderResponse::class.java)
    }

    fun findAllById(ids: Collection<UUID>): List<RegisterOrderEntity> {
        return registerOrderRepository.findAllById(ids)
    }

    //Tìm những order nào mà không có dịch vụ nào ở trong để xóa
    fun deleteByCandidateOrderIds(candidateDeleteOrderIds: List<UUID>): List<RegisterOrderEntity> {
        if (candidateDeleteOrderIds.isEmpty()) return listOf()

        val orderIdsWithoutService =
            registerOrderRepository.findOrderIdsWithoutService(candidateDeleteOrderIds)

        if (orderIdsWithoutService.isEmpty()) return listOf()

        return orderIdsWithoutService.map {
            it.isOutService = true
            it
        }.run {
            registerOrderRepository.saveAll(this)
        }

    }

    fun updateRegisterOrderStatusByRegisterId(registerId: UUID) {
        registerOrderRepository.findByRegisterIdAndIsDeletedFalseAndIsActiveTrue(registerId).mapTo(mutableSetOf()) {
            if (it.id == null) throw RegisterOrderException("idNull", "Có phiếu chỉ định của hồ sơ bị null")
            it.id
        }.forEach {
            updateRegisterOrderStatus(it)
        }
    }


    fun updateRegisterOrderStatus(
        registerOrderId: UUID? = null,
        registerOrderNumber: String? = null,
    ) {
        require(registerOrderId != null || registerOrderNumber != null) {
            "Either registerOrderId or registerOrderNumber must be provided"
        }

        val registerOrder = when {
            registerOrderId != null ->
                findById(registerOrderId)

            else -> findByRegisterOrderNumber(registerOrderNumber!!)
        }

        val servicesInOrder =
            registerServiceRepository
                .findAllByRegisterOrderIdAndIsDeletedFalseAndIsActiveTrue(registerOrder.id!!)

        val newStatus = calculateRegisterOrderStatus(servicesInOrder)
            ?: return

        if (registerOrder.status != newStatus) {
            registerOrder.status = newStatus
            registerOrderRepository.save(registerOrder)
        }
    }

    private fun calculateRegisterOrderStatus(
        services: List<RegisterServiceEntity>,
    ): RegisterOrderStatus? {
        return when {
            services.any { it.status == RegisterServiceStatus.EXECUTING } ->
                RegisterOrderStatus.EXECUTING

            services.any { it.status == RegisterServiceStatus.PENDING_EXECUTION } ->
                RegisterOrderStatus.PENDING

            services.all { it.status == RegisterServiceStatus.CREATED } ->
                RegisterOrderStatus.CREATED

            services.all { it.status == RegisterServiceStatus.EXECUTED } ->
                RegisterOrderStatus.EXECUTED

            services.all { it.status == RegisterServiceStatus.CANCELED } ->
                RegisterOrderStatus.CANCELED

            else -> null
        }
    }
}