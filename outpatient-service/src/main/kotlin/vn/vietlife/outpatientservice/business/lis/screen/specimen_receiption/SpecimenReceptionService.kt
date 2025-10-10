package vn.vietlife.outpatientservice.business.lis.screen.specimen_receiption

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
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.event.Cls2LisEvent
import vn.vietlife.outpatientservice.business.lis.entity.SpecimenStatus
import vn.vietlife.outpatientservice.business.lis.specimen.SpecimenService
import vn.vietlife.outpatientservice.business.lis.specimen.SpecimenTestService
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.time.LocalDateTime
import java.util.*


@Service
class SpecimenReceptionService(
    val specimenReceptionRepository: SpecimenReceptionRepository,
    val specimenReceptionJDBCClient: SpecimenReceptionJDBCClient,
    val serviceResultHeaderService: ServiceResultHeaderService,
    val specimenService: SpecimenService,
    val specimenTestService: SpecimenTestService,
    val eventPublisher: ApplicationEventPublisher,
    val modelMapper: ModelMapper,
    val adminClient: AdminClient
) {
    fun findBySid(sid: String): SpecimenReceptionResponse {
        return specimenReceptionJDBCClient.findBySid(sid)
            .orElseThrow { NotFoundException("specimenReception.notFound", "specimenReception by SID not found") }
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
        adminClient.getEmployeeById(param.collectedBy).run {
            if (this.status == HttpStatus.OK.value()) this.data else throw ValidationException(
                "collectedBy.invalid",
                "collectedBy.invalid"
            )
        }
        val specimen = specimenService.findBySid(sid)
        modelMapper.map(param, specimen)
        specimen.status = SpecimenStatus.COLLECTED
        specimen.collectedAt = LocalDateTime.now()

        val serviceResultHeaders = serviceResultHeaderService.findAllByRegisterOrderId(specimen.registerOrderId!!)
        serviceResultHeaders.forEach {
            it.status = ClsServiceResultHeaderStatus.RECEIVED
        }
        eventPublisher.publishEvent(Cls2LisEvent(sid))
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
        //hau to: 240606-00123_1
        // 240606-00123_2
        //[1,2]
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