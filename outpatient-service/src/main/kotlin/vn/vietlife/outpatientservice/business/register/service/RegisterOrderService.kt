package vn.vietlife.outpatientservice.business.register.service

import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.user.UserStatus
import vn.vietlife.outpatientservice.business.event.MoveRegisterOrderSendOutEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.examination.entity.ExamEntity
import vn.vietlife.outpatientservice.business.register.dto.request.RegisterServiceInformation
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterOrderNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterOrderRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.datetime.DateTimeUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.feign.AdminClient
import java.util.*

@Service
@Transactional
class RegisterOrderService(
    private val registerOrderRepository: RegisterOrderRepository,
    private val seqGenerateTableService: SeqGenerateTableService,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
) {
    fun findById(registerOrderId: UUID): RegisterOrderEntity {
        return registerOrderRepository.findById(registerOrderId).orElseThrow {
            NotFoundException(
                "registerOrder.notFound",
                "RegisterOrder not found for registerOrderNumber $registerOrderId"
            )
        }
    }

    fun findByRegisterOrderNumber(registerOrderNumber: String): RegisterOrderEntity {
        return registerOrderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            RegisterOrderNotFoundException(
                "registerOrder.notFound",
                "RegisterOrder not found for registerOrderNumber $registerOrderNumber"
            )
        }
    }

    //CẬP NHẬT LẠI PHIẾU CHỈ ĐỊNH (REGISTER ORDER) -> GỬI NGOÀI TRƯỜNG HỢP MÁY HỎNG HOẶC LÝ DO GÌ ĐÓ KO THỰC HIỆN ĐƯỢC
    @EventListener
    @Transactional
    fun onOutsourcedTestEventEvent(event: MoveRegisterOrderSendOutEvent) {
        val registerOrder = findByRegisterOrderNumber(event.registerOrderNumber)
        registerOrder.isOutService = true
    }

    @EventListener
    fun onRegisterOrderExecutedEvent(event: RegisterOrderExecutedEvent) {
        val registerOrder = findById(event.registerOrderId)
        registerOrder.status = RegisterOrderEntity.RegisterOrderStatus.EXECUTED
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

    fun getRegisterOrderHistories(registerId: UUID) =
        registerOrderRepository.getRegisterOrderHistories(registerId, UserStatus.ACTIVE.name)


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
        exam: ExamEntity,
    ): RegisterOrderEntity {
        //Neu dich vu isOutService = true -> tao moi
        //Neu dich vu isOutService = false -> nếu đã có thì thôi, nếu chưa có
        val service = registerServiceInfo.serviceId
            .let(adminClient::getServiceByIdDetail)
            .takeIf { it.status == HttpStatus.OK.value() }
            ?.data

        if (service?.isOutService == true) {
            return registerOrderRepository.save(
                RegisterOrderEntity(
                    regNum = registerEntity.code,
                    patientId = registerEntity.patientId,
                    registerId = registerEntity.id,
                    examId = exam.id,
                    registerOrderNumber = generateServiceDocNum(service.code!!, registerEntity),
                    isOutService = true,
                    serviceTypeId = service.serviceTypeId,
                    serviceGroupId = service.serviceGroupId,
                    deptOrder = requestUtils.getDepartmentId(),
                    deptService = registerServiceInfo.deptService,
                    userOrder = requestUtils.getEmployeeId(),
                    status = RegisterOrderEntity.RegisterOrderStatus.CREATED
                )
            )
        }

        val registerOrder = getRegisterOrderByRegisterIdAndServiceGroupId(
            registerId = registerEntity.id!!,
            serviceGroupId = registerServiceInfo.serviceGroupId,
            isOutService = false
        )
        if (registerOrder == null) {
            return registerOrderRepository.save(
                RegisterOrderEntity(
                    regNum = registerEntity.code,
                    patientId = registerEntity.patientId,
                    registerId = registerEntity.id,
                    examId = exam.id,
                    registerOrderNumber = generateServiceDocNum(service?.code!!, registerEntity),
                    isOutService = false,
                    serviceTypeId = service.serviceTypeId,
                    serviceGroupId = service.serviceGroupId,
                    deptOrder = requestUtils.getDepartmentId(),
                    deptService = registerServiceInfo.deptService,
                    userOrder = requestUtils.getEmployeeId(),
                    status = RegisterOrderEntity.RegisterOrderStatus.CREATED
                )
            )
        }
        return registerOrder

    }

    fun getRegisterOrderByRegisterIdAndServiceGroupId(
        registerId: UUID,
        serviceGroupId: UUID,
        isOutService: Boolean = false,
    ): RegisterOrderEntity? {
        return registerOrderRepository.findFirstByRegisterIdAndServiceGroupIdAndIsOutService(
            registerId,
            serviceGroupId,
            isOutService
        )
    }


}