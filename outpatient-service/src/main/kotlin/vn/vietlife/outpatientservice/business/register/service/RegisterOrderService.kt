package vn.vietlife.outpatientservice.business.register.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity
import vn.vietlife.outpatientservice.business.register.entity.RegisterOrderEntity
import vn.vietlife.outpatientservice.business.register.exception.RegisterOrderNotFoundException
import vn.vietlife.outpatientservice.business.register.repository.RegisterOrderRepository
import vn.vietlife.utils.datetime.DateTimeUtils

@Service
@Transactional
class RegisterOrderService(
    private val registerOrderRepository: RegisterOrderRepository,
    private val seqGenerateTableService: SeqGenerateTableService,
) {
    fun findByRegisterOrderNumber(registerOrderNumber: String): RegisterOrderEntity {
        return registerOrderRepository.findByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            RegisterOrderNotFoundException(
                "registerOrder.notFound",
                "RegisterOrder not found for registerOrderNumber $registerOrderNumber"
            )
        }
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
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        return "AA.${serviceGroupCode}.${dateCode}.${current}"
    }

    fun getRegisterOrderHistories(registerId: Long) = registerOrderRepository.getRegisterOrderHistories(registerId)

    fun findByRegisterIdAndExamIdAndIsDeletedFalse(registerId: Long, examId: Long): List<RegisterOrderEntity> {
        return registerOrderRepository.findByRegisterIdAndExamIdAndIsDeletedFalse(registerId, examId)
    }

    fun softDeleteAllByRegisterIdAndExamId(registerId: Long, examId: Long) {
        registerOrderRepository.softDeleteAllByRegisterIdAndExamId(registerId, examId)
    }

    fun softDeleteAllByRegisterId(registerId: Long) {
        registerOrderRepository.softDeleteAllByRegisterId(registerId)
    }
}