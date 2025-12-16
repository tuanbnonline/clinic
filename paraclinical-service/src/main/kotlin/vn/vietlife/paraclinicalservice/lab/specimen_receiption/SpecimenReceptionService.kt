package vn.vietlife.paraclinicalservice.lab.specimen_receiption

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ServiceGroupTypeCode
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.event.Lab2LisEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestService
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.OutpatientClient
import java.time.LocalDateTime
import java.util.*


@Service
class SpecimenReceptionService(
    val specimenReceptionRepository: SpecimenReceptionRepository,
    val specimenReceptionJDBCClient: SpecimenReceptionJDBCClient,
    val labServiceResultHeaderService: LabServiceResultHeaderService,
    val specimenService: SpecimenService,
    val specimenTestService: SpecimenTestService,
    val eventPublisher: ApplicationEventPublisher,
    val modelMapper: ModelMapper,
    val adminClient: AdminClient,
    val outpatientClient: OutpatientClient,
) {
    fun findBySid(sid: String): SpecimenReceptionResponse {
        return specimenReceptionJDBCClient.findBySid(sid)
            .orElseThrow { NotFoundException("specimenReception.notFound", "Không tìm thấy SID.") }
    }

    fun findAllPrescribedServiceBySid(sid: String, pageable: Pageable): Page<PrescribedServiceReceptionResponse> {
        return specimenReceptionRepository.findAllPrescribedServiceBySidAndServiceGroupTypeCode(
            sid,
            ServiceGroupTypeCode.XN.value,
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

        val specimen = specimenService.findBySid(sid)
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        val now = LocalDateTime.now()
        specimen.collectedAt = now
        val serviceIds = specimenTestService.findAllBySid(sid).map { it.serviceId!! }.toSet()
        adminClient.findAllServiceDetailByIdIn(serviceIds).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw OperationException(
                "adminClient.findAllServiceDetailByIdIn.failed",
                "Có lỗi khi lấy thông tin dịch vụ."
            )
        }?.mapNotNull { it.timeProcess }?.maxOrNull()?.let {
            specimen.estimateAt = now.plusMinutes(it.toLong())
        }

        val isOutService =
            specimenReceptionJDBCClient.findIsOutServiceByRegisterOrderId(specimen.registerOrderId!!).orElseThrow {
                NotFoundException("registerOrder.notFound", "Không tìm thấy phiếu chỉ dịnh")
            }

        val status =
            if (isOutService) ClsServiceResultHeaderStatus.RECEIVED else ClsServiceResultHeaderStatus.PROCESSING
        val serviceResultHeaders = labServiceResultHeaderService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        serviceResultHeaders.forEach {
            it.status = status
        }

        eventPublisher.publishEvent(Lab2LisEvent(sid))

        serviceResultHeaders.map { it.registerOrderId!! }.takeIf {
            it.isNotEmpty()
        }?.let {
//            outpatientClient.updateRegisterOrderStatus(it, RegisterOrderStatus.EXECUTING)
        }

        serviceResultHeaders.mapNotNull { it.registerServiceId }
            .takeIf {
                it.isNotEmpty()
            }?.forEach { registerServiceId ->
                outpatientClient.updateRegisterServiceStatus(registerServiceId, RegisterServiceStatus.EXECUTING)
            }
    }

    fun findAllBarcodeBySid(sid: String, serviceId: UUID, pageable: Pageable): Page<String> {
        val barcodes =
            specimenTestService.findAllBySidAndServiceId(sid, serviceId)
                .map { it.barcode!! }
                .flatMap { it }.toSet()
        val pageable: Pageable = PageRequest.of(pageable.pageNumber, pageable.pageSize)
        val paged: MutableList<String> = barcodes.stream()
            .skip(pageable.pageNumber.toLong() * pageable.pageSize)
            .limit(pageable.pageSize.toLong())
            .toList()
        return PageImpl(paged, pageable, barcodes.size.toLong())
    }

    @Transactional
    fun addBarcode(sid: String, serviceId: UUID) {
        val specimen = specimenService.findBySid(sid)
        //suffix: 240606-00123_1,240606-00123_2 ->[1,2]
        val max = specimen.barcode!!.map {
            it.split("_").getOrNull(1)?.toIntOrNull() ?: 0
        }.maxOf { it }
        val barcode = "${sid}_${max + 1}"
        specimen.barcode!!.add(barcode)
        specimenTestService.findAllBySidAndServiceId(sid, serviceId).forEach {
            it.barcode?.add(barcode)
        }
    }

    fun recollectSpecimen(sid: String, param: SpecimenReceptionRequest) {
        val specimen = specimenService.findBySid(sid)
        specimen.collectedAt = LocalDateTime.now()
    }
}