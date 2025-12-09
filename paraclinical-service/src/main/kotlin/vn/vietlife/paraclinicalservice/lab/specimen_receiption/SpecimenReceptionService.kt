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
import vn.vietlife.core.constant.outpatient.SpecimenStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.event.Lab2LisEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterOrderExecutingEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutedEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutingEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestService
import vn.vietlife.utils.exception.NotFoundException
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
    val outpatientClient: OutpatientClient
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
                "collectedBy.invalid"
            )
        }
        val specimen = specimenService.findBySid(sid)
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()

        val serviceResultHeaders = labServiceResultHeaderService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        serviceResultHeaders.forEach {
            it.status = ClsServiceResultHeaderStatus.PROCESSING
        }
        eventPublisher.publishEvent(Lab2LisEvent(sid))

        serviceResultHeaders.map { it.registerOrderId!! }.takeIf {
            it.isNotEmpty()
        }?.let {
            outpatientClient.updateRegisterOrderExecuting(it)
        }

        serviceResultHeaders.mapNotNull { it.registerServiceId }
            .takeIf {
                it.isNotEmpty()
            }?.let {
                outpatientClient.updateRegisterServiceExecuting(it)
            }
    }

    fun findAllBarcodeBySid(sid: String, pageable: Pageable): Page<String> {
        val barcodes = specimenService.findAllBarcodeBySid(sid)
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
            it.barcode = barcode
        }
    }
}