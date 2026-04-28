package vn.vietlife.paraclinicalservice.business.service

import jakarta.persistence.Table
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Primary
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.paraclinicalservice.business.dto.projection.ServiceResultHeaderProjection
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.LabServiceResultHeaderJdbcTemplate
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultHeaderRepository
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.event.LabDeletedService
import vn.vietlife.paraclinicalservice.lab.event.LabPrescribedService
import vn.vietlife.paraclinicalservice.lab.event.LabServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.LabServicePrescribedEvent
import vn.vietlife.paraclinicalservice.lab.routine.ResultHeaderPatientProjection
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedServiceFeignRequest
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
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả dịch vụ")
    }

    fun getByIdDetail(id: UUID): ServiceResultHeaderProjection {
        return serviceResultHeaderRepository.findDetailByIdAndIsDeletedAndIsActive(id)
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả dịch vụ")
    }

    fun getByRegisterServiceId(registerServiceId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByRegisterServiceIdAndIsDeletedAndIsActive(registerServiceId)
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả dịch vụ")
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
            NotFoundException("ClsServiceResultHeader.notFound", "Không tìm thấy kết quả dịch vụ")
        }
    }

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.findAllByRegisterOrderId(registerOrderId)
    }
    fun getAllByRegisterServiceIdIn(registerServiceIds: Collection<UUID>): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.findAllByRegisterServiceIdIn(registerServiceIds)
    }

    fun findFirstByRegisterOrderId(registerOrderId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findFirstByRegisterOrderId(registerOrderId).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "Không tìm thấy kết quả dịch vụ")
        }
    }

    fun findByRegisterOrderIdAndRegisterServiceId(registerOrderId: UUID, registerServiceId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByRegisterOrderIdAndRegisterServiceId(
            registerOrderId,
            registerServiceId
        ).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "Không tìm thấy kết quả dịch vụ")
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

    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): ResultHeaderPatientProjection {
        return serviceResultHeaderRepository.findPatientDTOByRegisterOrderId(registerOrderId).orElseThrow {
            throw NotFoundException("registerOrder.notFound", "Không tìm thấy phiếu chỉ định")
        }
    }

    fun findAllResultHeaderIdByBarcode(barcode: String): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.findAllResultHeaderIdByBarcode(barcode);
    }

    fun onServicePrescribed(prescribedServices: List<LabPrescribedService>) {
        //CLS -> XN
        prescribedServices.filter {
            it.serviceTypeCode == ServiceType.XN.code
        }.map {
            modelMapper.map(it, LabPrescribedService::class.java)
        }.takeIf {
            it.isNotEmpty()
        }?.let {
            eventPublisher.publishEvent(LabServicePrescribedEvent(it))
        }
    }

    fun softDeleteAllByResultHeaderIdIn(resultHeaderIds: List<UUID>) {
        serviceResultHeaderRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }


    fun onPrescribedServiceDeleted(deletedParaclinicalServices: List<DeletedServiceFeignRequest>) {
        val registerOrderIds = deletedParaclinicalServices.map { it.registerOrderId!! }
        val serviceResulHeaders = serviceResultHeaderRepository.findAllByRegisterOrderIdIn(registerOrderIds)
        val serviceResulHeaderMap = serviceResulHeaders.associate { it.registerOrderId!! to it.id }

        val deletedPrescribedServices =
            deletedParaclinicalServices.map {
                modelMapper.map(it, LabDeletedService::class.java)
                    .apply {
                        resultHeaderId = serviceResulHeaderMap[it.registerOrderId]
                    }
            }
        eventPublisher.publishEvent(LabServiceDeletedEvent(deletedPrescribedServices))
    }

    fun getAllAttachmentByResultHeaderId(resultHeaderId: UUID): List<AttachmentFeignResponse> {
        return attachmentService.getAllAttachmentByObjectIdAndObjectType(
            resultHeaderId,
            ObjectType.SERVICE_RESULT_HEADER
        )
    }
}
