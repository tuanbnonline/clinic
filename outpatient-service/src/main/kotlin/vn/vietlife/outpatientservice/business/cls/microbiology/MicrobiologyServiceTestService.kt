package vn.vietlife.outpatientservice.business.cls.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.outpatientservice.business.cls.ServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.AntibiogramServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.AntibiogramServiceTestResultDetail
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.CultivationServiceTestResult
import vn.vietlife.outpatientservice.business.cls.entity.microbiology.MicroObservationServiceTestResult
import vn.vietlife.outpatientservice.business.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient

@Service
class MicrobiologyServiceTestService(
    val serviceResultHeaderService: ServiceResultHeaderService,
    val microObservationServiceTestResultRepository: MicroObservationServiceTestResultRepository,
    val cultivationServiceTestResultRepository: CultivationServiceTestResultRepository,
    val antibiogramServiceTestResultRepository: AntibiogramServiceTestResultRepository,
    val antibiogramServiceTestResultDetailRepository: AntibiogramServiceTestResultDetailRepository,
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
) {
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

    fun findByRegisterOrderNumberAndServiceId(registerOrderNumber: String, serviceId: Long): Any {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        val service = adminClient.getServiceById(serviceId).run {
            if (status == HttpStatus.OK.value()) this.data!! else throw NotFoundException(
                "service.notFound", "serviceId not found"
            )
        }
        return when (service.serviceGroupCode) {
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


        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        //ANTIBIOGRAM,CULTIVATION,MICRO_OBSERVATION
        val dto = modelMapper.map(serviceResultHeader, MicrobiologyServiceTestResponse::class.java)

        val serviceTestResult = findByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
        when (serviceTestResult) {
            is MicroObservationServiceTestResult -> {

                dto.microObservation = modelMapper.map(serviceTestResult, MicroObservation::class.java)
            }

            is CultivationServiceTestResult -> {
                val serviceTestResult = findByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
                dto.cultivation = modelMapper.map(serviceTestResult, Cultivation::class.java)
            }

            is AntibiogramServiceTestResult -> {
                val serviceTestResult = findByRegisterOrderNumberAndServiceId(
                    registerOrderNumber,
                    serviceId
                ) as AntibiogramServiceTestResult
                val antibiogram = modelMapper.map(serviceTestResult, Antibiogram::class.java)
                antibiogram.details =
                    antibiogramServiceTestResultDetailRepository.findAllByAntibiogramId(serviceTestResult.id!!).map {
                        modelMapper.map(it, AntibiogramDetail::class.java)
                    }

                dto.antibiogram = antibiogram
            }
        }

        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String, serviceId: Long, param: MicrobiologyServiceTestRequest
    ): MicrobiologyServiceTestResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        modelMapper.map(param, serviceResultHeader)
        val serviceTestResult = findByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
        when (serviceTestResult) {
            is MicroObservationServiceTestResult -> {
                modelMapper.map(param.microObservation, serviceTestResult)
            }

            is CultivationServiceTestResult -> {
                modelMapper.map(param.cultivation, serviceTestResult)
            }

            is AntibiogramServiceTestResult -> {
                val antibiogram = param.antibiogram!!
                modelMapper.map(antibiogram, serviceTestResult)
                antibiogramServiceTestResultDetailRepository.softDeleteAllByAntibiogramId(antibiogram.id!!)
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
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        val serviceTestResult = findByRegisterOrderNumberAndServiceId(registerOrderNumber, serviceId)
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
    fun deliveryResult(registerOrderNumber: String): MicrobiologyServiceTestResponse {
        val serviceResultHeader = serviceResultHeaderService.findByRegisterOrderNumber(registerOrderNumber)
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

        return MicrobiologyServiceTestResponse()
    }
}