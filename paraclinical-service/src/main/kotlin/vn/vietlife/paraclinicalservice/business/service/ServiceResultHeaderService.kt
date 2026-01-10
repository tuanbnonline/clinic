package vn.vietlife.paraclinicalservice.business.service

import jakarta.persistence.Table
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultHeaderStatusResponse
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.LabServiceResultHeaderJdbcTemplate
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultHeaderRepository
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.event.LabDeletedPrescribedService
import vn.vietlife.paraclinicalservice.lab.event.LabPrescribedServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.LabPrescribedService
import vn.vietlife.paraclinicalservice.lab.event.LabPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.routine.ResultHeaderPatientProjection
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedParaclinicalService
import vn.vietlife.utils.feign.dto.request.paraclinical.PrescribedParaclinicalService
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Primary
@Service
@Transactional
class ServiceResultHeaderService(
    private val serviceResultHeaderRepository: ServiceResultHeaderRepository,
    private val jpaUtils: JpaUtils,
) {

    fun getById(id: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByIdAndIsDeletedAndIsActive(id)
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả")
    }

    fun getByRegisterServiceId(registerServiceId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByRegisterServiceIdAndIsDeletedAndIsActive(registerServiceId)
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả")
    }

    fun save(entity: ServiceResultHeader): ServiceResultHeader {
        return serviceResultHeaderRepository.save(entity)
    }

    fun createServiceResultHeader(
        entity: ServiceResultHeader,
        serviceTypeCode: ServiceType? = null,
    ): ServiceResultHeader {
        return entity.apply {
            code = generateCode(serviceTypeCode = serviceTypeCode?.code ?: "")
            serviceResultHeaderRepository.save(this)
        }
    }

    fun updateServiceResultHeader(id: UUID, entity: ServiceResultHeader): ServiceResultHeader {
        getById(id)
        return entity.apply {
            serviceResultHeaderRepository.save(this)
        }
    }


    fun generateCode(serviceTypeCode: String): String {
        val tableName = ServiceResultHeader::class.java.getAnnotation(Table::class.java)?.name
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq: String =
            "${jpaUtils.getCurrentSeqByTableName("${tableName}_${serviceTypeCode.lowercase()}")}".padStart(
                5,
                '0'
            )
        return "${serviceTypeCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("${tableName}_${serviceTypeCode.lowercase()}")
        }
    }
}


@Service
class LabServiceResultHeaderService(
    private val jpaUtils: JpaUtils,
    private val attachmentService: AttachmentService,
    private val serviceResultHeaderJdbcTemplate: LabServiceResultHeaderJdbcTemplate,
    private val serviceResultHeaderRepository: ServiceResultHeaderRepository,
    private val eventPublisher: ApplicationEventPublisher,
    private val modelMapper: ModelMapper
) : ServiceResultHeaderService(
    serviceResultHeaderRepository,
    jpaUtils
) {
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): ServiceResultHeader {
        return serviceResultHeaderRepository.findFirstByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.findAllByRegisterOrderId(registerOrderId)
    }

    fun findFirstByRegisterOrderId(registerOrderId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findFirstByRegisterOrderId(registerOrderId).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun findByRegisterOrderIdAndRegisterServiceId(registerOrderId: UUID, registerServiceId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByRegisterOrderIdAndRegisterServiceId(
            registerOrderId,
            registerServiceId
        ).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun saveAllLab(entities: List<ServiceResultHeader>): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.saveAll(entities)
    }


    fun findById(resultHeaderId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findById(resultHeaderId).orElseThrow {
            NotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader.notFound",
            )
        }
    }

    fun findServiceResultHeaderStatus(): List<ServiceResultHeaderStatusResponse> {
        return ClsServiceResultHeaderStatus.entries.filter {
            it != ClsServiceResultHeaderStatus.CANCEL
                    && it != ClsServiceResultHeaderStatus.PENDING_EXECUTION
                    && it != ClsServiceResultHeaderStatus.TAKE_IN
                    && it != ClsServiceResultHeaderStatus.CONFIRMED
                    && it != ClsServiceResultHeaderStatus.DRAFT
        }
            .map { ServiceResultHeaderStatusResponse(it.value, it.name) }
    }

    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): ResultHeaderPatientProjection {
        return serviceResultHeaderRepository.findPatientDTOByRegisterOrderId(registerOrderId).orElseThrow {
            throw NotFoundException("registerOrder.notFound", "registerOrder.notFound")
        }
    }

    fun findRoutineServiceResultHeaderStatus(): List<ServiceResultHeaderStatusResponse> {
        return ClsServiceResultHeaderStatus.entries.mapNotNull {
            if (it == ClsServiceResultHeaderStatus.DRAFT
                || it == ClsServiceResultHeaderStatus.RECEIVED
                || it == ClsServiceResultHeaderStatus.PENDING_EXECUTION
                || it == ClsServiceResultHeaderStatus.TAKE_IN
                || it == ClsServiceResultHeaderStatus.TAKE_OUT
                || it == ClsServiceResultHeaderStatus.CONFIRMED
                || it == ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
            )
                null
            else
                ServiceResultHeaderStatusResponse(it.value, it.name)
        }
    }


    fun findOtherServiceResultHeaderStatus(): List<ServiceResultHeaderStatusResponse> {
        return ClsServiceResultHeaderStatus.entries.mapNotNull {
            if (
                it == ClsServiceResultHeaderStatus.DRAFT
                || it == ClsServiceResultHeaderStatus.RECEIVED
                || it == ClsServiceResultHeaderStatus.CONFIRMED
                || it == ClsServiceResultHeaderStatus.PENDING_EXECUTION
                || it == ClsServiceResultHeaderStatus.TAKE_IN
                || it == ClsServiceResultHeaderStatus.TAKE_OUT
                || it == ClsServiceResultHeaderStatus.CANCEL
            )
                null
            else
                ServiceResultHeaderStatusResponse(it.value, it.name)
        }
    }

    fun findOutServiceResultHeaderStatus(): List<ServiceResultHeaderStatusResponse> {
        val resultHeaderStatuses = listOf(
            ClsServiceResultHeaderStatus.RECEIVED,
            ClsServiceResultHeaderStatus.PENDING_RESULT,
            ClsServiceResultHeaderStatus.TAKE_OUT,
            ClsServiceResultHeaderStatus.COMPLETE
        )
        return resultHeaderStatuses.map {
            ServiceResultHeaderStatusResponse(it.value, it.name)
        }
    }

    fun findAllResultHeaderIdByBarcode(barcode: String): List<UUID> {
        return serviceResultHeaderJdbcTemplate.findAllResultHeaderIdByBarcode(barcode);
    }

    fun onPrescribedServicePaymentCompleted(prescribedServices: List<PrescribedParaclinicalService>) {
        //CLS -> XN
        prescribedServices.filter {
            it.serviceTypeCode == ServiceType.XN.code
        }.map {
            modelMapper.map(it, LabPrescribedService::class.java)
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(LabPrescribedServiceEvent(it))
        }
    }

    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>) {
        serviceResultHeaderRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }


    fun onPrescribedServiceDeleted(deletedParaclinicalServices: List<DeletedParaclinicalService>) {
        val registerOrderIds = deletedParaclinicalServices.map { it.registerOrderId!! }
        val serviceResulHeaders = serviceResultHeaderRepository.findAllByRegisterOrderIdIn(registerOrderIds)
        val serviceResulHeaderMap = serviceResulHeaders.associate { it.registerOrderId!! to it.id }

        val deletedPrescribedServices =
            deletedParaclinicalServices.map {
                modelMapper.map(it, LabDeletedPrescribedService::class.java)
                    .apply {
                        resultHeaderId = serviceResulHeaderMap[it.registerOrderId]
                    }
            }
        eventPublisher.publishEvent(LabPrescribedServiceDeletedEvent(deletedPrescribedServices))
    }

    fun getAllAttachmentByResultHeaderId(resultHeaderId: UUID): List<AttachmentFeignResponse> {
        return attachmentService.getAllAttachmentByObjectIdAndObjectType(
            resultHeaderId,
            ObjectType.SERVICE_RESULT_HEADER
        )
    }
}
