package vn.vietlife.paraclinicalservice.lab.specimen

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.entity.Specimen
import vn.vietlife.paraclinicalservice.lab.entity.SpecimenBarcode
import vn.vietlife.paraclinicalservice.lab.event.LabServiceExecuteEvent
import vn.vietlife.paraclinicalservice.lab.event.PrescribedService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*


@Service
class SpecimenService(
    private val labServiceResultHeaderService: LabServiceResultHeaderService,
    private val specimenRepository: SpecimenRepository,
    private val specimenTestRepository: SpecimenTestRepository,
    private val specimenBarCodeRepository: SpecimenBarCodeRepository,
    private val specimenJDBCClient: SpecimenJDBCClient,
    private val requestUtils: RequestUtils,
    private val adminClient: AdminClient,
    private val modelMapper: ModelMapper,
    private val outpatientClient: OutpatientClient,
    private val jpaUtils: JpaUtils,
    private val eventPublisher: ApplicationEventPublisher
) {
    val DELIMITER = "-"
    fun saveAll(entities: List<Specimen>): List<Specimen> {
        return specimenRepository.saveAll(entities)
    }

    fun getNextSid(): String {
        val seq = jpaUtils.getCurrentSeqByTableName("sid")
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))

        return "${date}-${seq.toString().padStart(5, '0')}".also {
            jpaUtils.increaseSeqByTableName("sid")
        }
    }

    fun getFirstBarcodeBySid(sid: String): String {
        return "${sid}${DELIMITER}1"
    }


    fun findBySid(sid: String): Specimen =
        specimenRepository.findBySid(sid).orElseThrow { NotFoundException("sid.notFound", "sid.notFound") }

    fun findAllByRegisterOrderIdIn(registerOrderIds: List<UUID>): List<Specimen> =
        specimenRepository.findAllByRegisterOrderIdIn(registerOrderIds)


    fun findByRegisterOrderId(registerOrderId: UUID): Specimen =
        specimenRepository.findByRegisterOrderId(registerOrderId)
            .orElseThrow { NotFoundException("registerOrderId.notFound", "registerOrderId not found") }

    fun findSampleTypeNameByCategoryId(id: UUID): String =
        specimenRepository.findSampleTypeNameByCategoryId(id)
            .orElseThrow { NotFoundException("sampleType.notFound", "sampleType not found") }

    fun findAllBarcodeBySid(sid: String): List<String> {
        return findBySid(sid).barcode!!
    }

    fun getReceptionSpecimenBySid(sid: String): SpecimenReceptionResponse {
        return specimenJDBCClient.findBySid(sid)
            .orElseThrow { NotFoundException("specimenReception.notFound", "Không tìm thấy SID.") }
    }

    fun findAllPrescribedServiceBySid(sid: String, pageable: Pageable): Page<PrescribedServiceReceptionResponse> {
        return specimenRepository.findAllPrescribedServiceBySidAndServiceType(
            sid,
            ServiceType.XN.name,
            pageable
        )
    }

    @Transactional
    fun collectSpecimen(sid: String, param: SpecimenReceptionRequest) {
        adminClient.getEmployeeById(param.collectedBy!!).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw ValidationException(
                "collectedBy.invalid",
                "Người lấy mẫu không hợp lệ."
            )
        }

        val specimen = findBySid(sid)
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        val now = LocalDateTime.now()
        specimen.collectedAt = now
        val serviceIds = specimenTestRepository.findAllBySid(sid).map { it.serviceId!! }.toSet()
        adminClient.findAllServiceDetailByIdIn(serviceIds).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw OperationException(
                "adminClient.findAllServiceDetailByIdIn.failed",
                "Có lỗi khi lấy thông tin dịch vụ."
            )
        }?.mapNotNull { it.timeProcess }?.maxOrNull()?.let {
            specimen.estimateAt = now.plusMinutes(it.toLong())
        }

//        val isOutService =
//            specimenJDBCClient.findIsOutServiceByRegisterOrderId(specimen.registerOrderId!!).orElseThrow {
//                NotFoundException("registerOrder.notFound", "Không tìm thấy phiếu chỉ dịnh")
//            }

//        val status =
//            if (isOutService) ClsServiceResultHeaderStatus.RECEIVED else ClsServiceResultHeaderStatus.PROCESSING
//        val serviceResultHeaders = labServiceResultHeaderService.findAllByRegisterOrderId(specimen.registerOrderId!!)
//        serviceResultHeaders.forEach {
//            it.status = status
//        }

//        eventPublisher.publishEvent(Lab2LisEvent(sid))
//
//        serviceResultHeaders.map { it.registerOrderId!! }.takeIf {
//            it.isNotEmpty()
//        }?.let {
//            outpatientClient.updateRegisterOrderStatus(it, RegisterOrderStatus.EXECUTING)
//        }

//        serviceResultHeaders.mapNotNull { it.registerServiceId }
//            .takeIf {
//                it.isNotEmpty()
//            }?.forEach { registerServiceId ->
//                outpatientClient.updateRegisterServiceStatus(registerServiceId, RegisterServiceStatus.EXECUTING)
//            }
    }

    fun findAllBarcodeBySid(sid: String, registerServiceId: UUID, pageable: Pageable): Page<String> {
        return specimenBarCodeRepository.findAllBarcodeBySidAndRegisterServiceId(sid, registerServiceId, pageable)
    }

    @Transactional
    fun addBarcode(sid: String, registerServiceId: UUID) {
        //suffix: 240606-00123-1,240606-00123-2 ->[1,2]
        val barcodes = specimenBarCodeRepository.findAllBySid(sid).map { it.barcode!! }
        val max = barcodes.map {
            it.split(DELIMITER).getOrNull(2)?.toIntOrNull() ?: 0
        }.maxOf { it }
        val newBarcode = "${sid}${DELIMITER}${max + 1}"
        specimenBarCodeRepository.save(SpecimenBarcode().apply {
            this.sid = sid
            this.registerServiceId = registerServiceId
            this.barcode = newBarcode
        })
    }

    @Transactional
    fun recollectSpecimen(sid: String, param: SpecimenReceptionRequest) {
        val specimen = findBySid(sid)
        specimen.collectedAt = LocalDateTime.now()
    }

    @Transactional
    fun executeService(sid: String, param: ExecutionServiceRequest) {
        val registerServices =
            specimenRepository.findAllRegisterServiceBySidAndServiceIdIn(sid, param.registerServiceIds!!)
        val hasLisService = registerServices.any { it.lis == true }
        if (hasLisService && param.labAnalyzerId == null) {
            throw OperationException(
                "executeService.labAnalyzerId.invalid",
                "Máy thực hiện không được trống."
            )
        }
        registerServices.map {
            modelMapper.map(it, PrescribedService::class.java).apply {
                isSentOut = it.outService
                isLis = it.lis
            }
        }.takeIf { it.isNotEmpty() }
            ?.let {
                eventPublisher.publishEvent(LabServiceExecuteEvent(param.labAnalyzerId, it))
            }
    }

    fun findAllBySidIn(sids: Collection<String>): List<Specimen> {
        return specimenRepository.findAllBySidIn(sids)
    }
}
