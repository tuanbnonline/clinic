package vn.vietlife.outpatientservice.business.lis.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.outpatientservice.business.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.LisServiceResultHeaderService
import vn.vietlife.outpatientservice.business.lis.LisSpecimenService
import vn.vietlife.outpatientservice.business.lis.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.ServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.*
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient

@Service
class MicrobiologyServiceTestService(
    val evenPublisher: ApplicationEventPublisher,
    val registerOrderService: RegisterOrderService,
    val lisSpecimenService: LisSpecimenService,
    val lisServiceResultHeaderService: LisServiceResultHeaderService,
    val microObservationServiceTestResultRepository: MicroObservationServiceTestResultRepository,
    val cultivationServiceTestResultRepository: CultivationServiceTestResultRepository,
    val antibiogramServiceTestResultRepository: AntibiogramServiceTestResultRepository,
    val antibiogramServiceTestResultDetailRepository: AntibiogramServiceTestResultDetailRepository,
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
    val cultivationServiceTestResultDetailRepository: CultivationServiceTestResultDetailRepository,
) {
    companion object {
        val microbiologyServiceGroupCode = listOf(
            ServiceGroupCode.XNVS_KSD.code,
            ServiceGroupCode.XNVS_NCDD.code,
            ServiceGroupCode.XNVS_STN.code,
        )

    }

    @EventListener
    fun onMicrobiologyPrescribedServiceEvent(event: MicrobiologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        prescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNVS_STN.code }
            .map {
                modelMapper.map(it, MicroObservationServiceTestResult::class.java).apply {
                    status = ServiceResultTestStatus.DRAFT
                }
            }.also {
                microObservationServiceTestResultRepository.saveAll(it)
            }

        prescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNVS_NCDD.code }
            .map {
                modelMapper.map(it, CultivationServiceTestResult::class.java).apply {
                    status = ServiceResultTestStatus.DRAFT
                }
            }.also {
                cultivationServiceTestResultRepository.saveAll(it)
            }

        prescribedServices.filter { it.serviceGroupCode == ServiceGroupCode.XNVS_KSD.code }
            .map {
                modelMapper.map(it, AntibiogramServiceTestResult::class.java).apply {
                    status = ServiceResultTestStatus.DRAFT
                }
            }.also {
                antibiogramServiceTestResultRepository.saveAll(it)
            }

    }

    fun validationByRegisterOrderNumber(registerOrderNumber: String) {
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.registerOrderNumber.invalid",
                "ServiceGroup.registerOrderNumber.invalid"
            )
        }
        if (serviceGroupCode !in microbiologyServiceGroupCode)
            throw ValidationException(
                "registerOrderNumber.invalid",
                "registerOrderNumber not is $microbiologyServiceGroupCode"
            )


    }

    fun validationByServiceId(serviceId: Long) {
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid",
                "Service.invalid"
            )
        }
        if (serviceGroupCode !in microbiologyServiceGroupCode)
            throw ValidationException(
                "ServiceId.invalid",
                "Service must is $microbiologyServiceGroupCode"
            )
    }

    fun findAllServiceTestResultByRegisterOrderNumberAndServiceId(
        registerOrderNumber: String,
        serviceId: Long
    ): ServiceTestResult {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) this.data!!.serviceGroupCode else throw NotFoundException(
                "service.notFound", "serviceId not found"
            )
        }
        return when (serviceGroupCode) {
            ServiceGroupCode.XNVS_STN.code -> {
                microObservationServiceTestResultRepository.findByServiceHeaderIdAndServiceId(
                    serviceResultHeader.id!!, serviceId
                ).orElseThrow {
                    NotFoundException(
                        "ServiceResultHeader.notFound", "service result header not found"
                    )
                }
            }

            ServiceGroupCode.XNVS_NCDD.code -> {
                cultivationServiceTestResultRepository.findByServiceHeaderIdAndServiceId(
                    serviceResultHeader.id!!, serviceId
                ).orElseThrow {
                    NotFoundException(
                        "ServiceResultHeader.notFound", "service result header not found"
                    )
                }
            }

            ServiceGroupCode.XNVS_KSD.code -> {
                antibiogramServiceTestResultRepository.findByServiceHeaderIdAndServiceId(
                    serviceResultHeader.id!!, serviceId
                ).orElseThrow {
                    NotFoundException(
                        "ServiceResultHeader.notFound", "service result header not found"
                    )
                }
            }

            else -> {
                throw ValidationException("serviceGroupCode.notSupport", "serviceGroupCode.notSupport")
            }
        }

    }

    fun findDetailByRegisterOrderNumber(registerOrderNumber: String, serviceId: Long): MicrobiologyServiceTestResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)

        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        //ANTIBIOGRAM,CULTIVATION,MICRO_OBSERVATION
        val dto = modelMapper.map(serviceResultHeader, MicrobiologyServiceTestResponse::class.java)

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen?.sid
        modelMapper.map(specimen, dto)

        val serviceTestResult =
            findAllServiceTestResultByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)

        when (serviceTestResult) {
            is MicroObservationServiceTestResult -> {
                dto.microObservation = modelMapper.map(serviceTestResult, MicroObservation::class.java)
            }

            is CultivationServiceTestResult -> {
                val serviceTestResult =
                    findAllServiceTestResultByRegisterOrderNumberAndServiceId(
                        registerOrderNumber,
                        serviceId
                    )
                val cultivation = modelMapper.map(serviceTestResult, Cultivation::class.java)
                cultivation.details =
                    cultivationServiceTestResultDetailRepository.findAllByCultivationId(serviceTestResult.id!!).map {
                        modelMapper.map(it, CultivationDetail::class.java)
                    }

                dto.cultivation = cultivation
            }

            is AntibiogramServiceTestResult -> {
                val serviceTestResult = findAllServiceTestResultByRegisterOrderNumberAndServiceId(
                    registerOrderNumber,
                    serviceId
                )

                val antibiogram = modelMapper.map(serviceTestResult, Antibiogram::class.java)
                antibiogram.details =
                    antibiogramServiceTestResultDetailRepository.findAllByAntibiogramId(serviceTestResult.id!!).map {
                        modelMapper.map(it, AntibiogramDetail::class.java)
                    }

                dto.antibiogram = antibiogram
            }
        }
        val status = registerOrderService.findByRegisterOrderNumber(registerOrderNumber).status
        dto.status = status?.name
        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String, serviceId: Long, param: MicrobiologyServiceTestRequest
    ): MicrobiologyServiceTestResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        modelMapper.map(param, serviceResultHeader)
        val serviceTestResult =
            findAllServiceTestResultByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
        when (serviceTestResult) {
            is MicroObservationServiceTestResult -> {
                modelMapper.map(param.microObservation, serviceTestResult)
            }

            is CultivationServiceTestResult -> {
                val cultivation = param.cultivation!!
                modelMapper.map(cultivation, serviceTestResult)
                antibiogramServiceTestResultDetailRepository.softDeleteAllByAntibiogramId(serviceTestResult.id!!)
                val details = cultivation.details
                if (details != null && details.isNotEmpty()) {
                    details.map {
                        modelMapper.map(it, CultivationServiceTestResultDetail::class.java)!!
                    }.let {
                        cultivationServiceTestResultDetailRepository.saveAll(it)
                    }
                }
            }

            is AntibiogramServiceTestResult -> {
                val antibiogram = param.antibiogram!!
                modelMapper.map(antibiogram, serviceTestResult)
                antibiogramServiceTestResultDetailRepository.softDeleteAllByAntibiogramId(serviceTestResult.id!!)
                val details = antibiogram.details
                if (details != null && details.isNotEmpty()) {
                    details.map {
                        modelMapper.map(it, AntibiogramServiceTestResultDetail::class.java)!!
                    }.let {
                        antibiogramServiceTestResultDetailRepository.saveAll(it)
                    }
                }
            }
        }
        return findDetailByRegisterOrderNumber(registerOrderNumber, serviceId)
    }

    @Transactional
    fun attachFile(registerOrderNumber: String, fileAttach: MultipartFile): String {
        return "http://localhost:8080/${registerOrderNumber}.doc"
    }

    @Transactional
    fun confirmResult(registerOrderNumber: String, serviceId: Long): MicrobiologyServiceTestResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        val serviceTestResult =
            findAllServiceTestResultByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
        when (serviceTestResult) {
            is MicroObservationServiceTestResult -> {
                serviceTestResult.status = ServiceResultTestStatus.CONFIRM
            }

            is CultivationServiceTestResult -> {
                serviceTestResult.status = ServiceResultTestStatus.CONFIRM
            }

            is AntibiogramServiceTestResult -> {
                serviceTestResult.status = ServiceResultTestStatus.CONFIRM
            }
        }


        return findDetailByRegisterOrderNumber(registerOrderNumber, serviceId)
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String) {
        validationByRegisterOrderNumber(registerOrderNumber)
        val serviceResultHeader = lisServiceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) this.data!! else throw NotFoundException(
                "serviceGroup.notFound", "serviceGroupId not found"
            )
        }.code
        when (serviceGroupCode) {
            ServiceGroupCode.XNVS_STN.code -> {
                microObservationServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
                    .all { it.status == ServiceResultTestStatus.CONFIRM }.let { allConfirmed ->
                        if (!allConfirmed) {
                            throw OperationException("service.allConfirmed", "All service of register not confirmed")
                        }
                    }
            }

            ServiceGroupCode.XNVS_NCDD.code -> {
                cultivationServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
                    .all { it.status == ServiceResultTestStatus.CONFIRM }.let { allConfirmed ->
                        if (!allConfirmed) {
                            throw OperationException("service.allConfirmed", "All service of register not confirmed")
                        }
                    }
            }

            ServiceGroupCode.XNVS_KSD.code -> {
                antibiogramServiceTestResultRepository.findAllByServiceHeaderId(serviceResultHeader.id!!)
                    .all { it.status == ServiceResultTestStatus.CONFIRM }.let { allConfirmed ->
                        if (!allConfirmed) {
                            throw OperationException("service.allConfirmed", "All service of register not confirmed")
                        }
                    }
            }

            else -> {
                throw ValidationException("serviceGroupCode.notSupport", "serviceGroupCode.notSupport")
            }
        }
        evenPublisher.publishEvent(RegisterOrderExecutedEvent(registerOrderNumber))
        evenPublisher.publishEvent(RegisterServiceExecutedEvent(registerOrderNumber))
    }
}