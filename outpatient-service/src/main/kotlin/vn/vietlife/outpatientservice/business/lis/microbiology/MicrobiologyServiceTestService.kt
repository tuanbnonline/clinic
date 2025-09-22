package vn.vietlife.outpatientservice.business.lis.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.ServiceGroupCode
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.outpatientservice.business.cls.ClsServiceResultHeaderService
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.outpatientservice.business.event.RegisterOrderExecutedEvent
import vn.vietlife.outpatientservice.business.event.RegisterServiceExecutedEvent
import vn.vietlife.outpatientservice.business.lis.specimen.LabSpecimenService
import vn.vietlife.outpatientservice.business.lis.entity.ServiceResultTestStatus
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.AntibiogramServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.AntibiogramServiceTestResultDetail
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationServiceTestResult
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationServiceTestResultDetail
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.CultivationStatus
import vn.vietlife.outpatientservice.business.lis.entity.microbiology.MicroObservationServiceTestResult
import vn.vietlife.outpatientservice.business.register.service.RegisterOrderService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.*

@Service
class MicrobiologyServiceTestService(
    val eventPublisher: ApplicationEventPublisher,
    val registerOrderService: RegisterOrderService,
    val lisSpecimenService: LabSpecimenService,
    val clsServiceResultHeaderService: ClsServiceResultHeaderService,
    val microObservationServiceTestResultRepository: MicroObservationServiceTestResultRepository,
    val cultivationServiceTestResultRepository: CultivationServiceTestResultRepository,
    val antibiogramServiceTestResultRepository: AntibiogramServiceTestResultRepository,
    val antibiogramServiceTestResultDetailRepository: AntibiogramServiceTestResultDetailRepository,
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
    val cultivationServiceTestResultDetailRepository: CultivationServiceTestResultDetailRepository,
    val requestUtils: RequestUtils,
    val fileClient: FileClient,
) {


    @EventListener
    fun onMicrobiologyPrescribedServiceEvent(event: MicrobiologyPrescribedServiceEvent) {

        val prescribedServices = event.prescribedServices
        val prescribedServiceGroupMap = prescribedServices.groupBy { it.registerOrderId!! }

        //Luu y bao gom ca xet nghiem gui ngoai
        val serviceResultHeaders = prescribedServiceGroupMap.map { (registerOrderId, group) ->
            val prescribedService = group.first()
            ServiceResultHeader().apply {
                this@apply.registerOrderId = registerOrderId
                serviceGroupId = prescribedService.serviceGroupId
                registerOrderNumber = prescribedService.registerOrderNumber
                deptService = prescribedService.deptService
                status = ClsServiceResultHeaderStatus.DRAFT
            }
        }.let {
            clsServiceResultHeaderService.saveAll(it)
        }
        val serviceResultHeaderMap = serviceResultHeaders.associate { it.registerOrderId!! to it.id }
        prescribedServices.forEach {
            val resultHeaderId = serviceResultHeaderMap[it.registerOrderId]
            val microObservation =
                modelMapper.map(it, MicroObservationServiceTestResult::class.java).apply {
                    this.resultHeaderId = resultHeaderId
                    status = ServiceResultTestStatus.DRAFT
                }
            microObservationServiceTestResultRepository.save(microObservation)

            val cultivation = modelMapper.map(it, CultivationServiceTestResult::class.java).apply {
                this.resultHeaderId = resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
            cultivationServiceTestResultRepository.save(cultivation)

            val antibiogram = modelMapper.map(it, AntibiogramServiceTestResult::class.java).apply {
                this.resultHeaderId = resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
            antibiogramServiceTestResultRepository.save(antibiogram)
        }
    }

    fun validationByRegisterOrderNumber(registerOrderNumber: String) {
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(
            registerOrderNumber
        )
        val serviceGroupCode = adminClient.getServiceGroupById(serviceResultHeader.serviceGroupId!!).run {
            if (status == HttpStatus.OK.value()) data!!.code else throw ValidationException(
                "ServiceGroup.registerOrderNumber.invalid", "ServiceGroup.registerOrderNumber.invalid"
            )
        }
        if (serviceGroupCode != ServiceGroupCode.XNVS.code) throw ValidationException(
            "registerOrderNumber.invalid", "registerOrderNumber not is ${ServiceGroupCode.XNVS.code}"
        )


    }

    fun validationByServiceId(serviceId: UUID) {
        val serviceGroupCode = adminClient.getServiceByIdDetail(serviceId).run {
            if (status == HttpStatus.OK.value()) data!!.serviceGroupCode else throw ValidationException(
                "Service.invalid", "Service.invalid"
            )
        }
        if (serviceGroupCode != ServiceGroupCode.XNVS.code) throw ValidationException(
            "ServiceId.invalid", "Service must is ${ServiceGroupCode.XNVS.code}"
        )
    }


    fun findDetailByRegisterOrderNumber(
        registerOrderNumber: String, serviceId: UUID
    ): MicrobiologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)

        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        //ANTIBIOGRAM,CULTIVATION,MICRO_OBSERVATION
        val dto = modelMapper.map(serviceResultHeader, MicrobiologyServiceTestResultResponse::class.java)

        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    MicrobiologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl =
                            "http://localhost:8888/file-service/api/v1/public/file/download/path/${it.storagePath}"
                    }
                } ?: emptyList()
            }

        dto.imageAttachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.MICROBIOLOGY).run {
                data?.map {
                    MicrobiologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl =
                            "http://localhost:8888/file-service/api/v1/public/file/download/path/${it.storagePath}"
                    }
                } ?: emptyList()
            }

        val specimen = lisSpecimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        dto.sid = specimen.sid
        dto.collectedAt = specimen.collectedAt

        microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent {
            dto.microObservation = modelMapper.map(it, MicroObservation::class.java)
        }


        cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent { cultivation ->
            dto.cultivation = modelMapper.map(cultivation, Cultivation::class.java)
            if (dto.cultivation?.cultivationStatus == CultivationStatus.NO_GROWTH)
                dto.cultivation?.noGrowthDuration = 48 //Không mọc sau 48h - mac dinh 48h
            dto.cultivation?.details =
                cultivationServiceTestResultDetailRepository.findAllByCultivationId(cultivation.id!!)
                    .map { detail ->
                        modelMapper.map(detail, CultivationDetail::class.java)
                    }
        }

        antibiogramServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent { antibiogram ->
            dto.antibiogram = modelMapper.map(antibiogram, Antibiogram::class.java)
            dto.antibiogram?.details =
                antibiogramServiceTestResultDetailRepository.findAllByAntibiogramId(antibiogram.id!!)
                    .map { detail ->
                        modelMapper.map(detail, AntibiogramDetail::class.java).apply {
                            id = detail.id
                        }
                    }
        }

        return dto
    }

    @Transactional
    fun save(
        registerOrderNumber: String,
        serviceId: UUID,
        param: MicrobiologyServiceTestRequest,
        resultHeaderAttachFile: List<MultipartFile>?,
        imageAttachFile: List<MultipartFile>?
    ): MicrobiologyServiceTestResultResponse {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)

        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        if (resultHeaderAttachFile != null && resultHeaderAttachFile.isNotEmpty()) {
            fileClient.uploadLocalMultipleFiles(
                resultHeaderAttachFile,
                serviceResultHeader.id!!,
                ObjectType.SERVICE_RESULT_HEADER
            )
        }

        if (imageAttachFile != null && imageAttachFile.isNotEmpty()) {
            fileClient.uploadLocalMultipleFiles(
                imageAttachFile,
                serviceResultHeader.id!!,
                ObjectType.MICROBIOLOGY
            )
        }

        modelMapper.map(param, serviceResultHeader)

        microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent {
            modelMapper.map(param.microObservation, it)
        }


        cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent { cultivation ->
            modelMapper.map(param.cultivation, cultivation)
            cultivationServiceTestResultDetailRepository.softDeleteAllByCultivationId(cultivation.id!!)
            param.cultivation?.details?.map { detail ->
                modelMapper.map(detail, CultivationServiceTestResultDetail::class.java).apply {
                    id = null
                    cultivationId = cultivation.id
                    quantity = detail.quantity?.toLong()
                }
            }?.takeIf { details ->
                details.isNotEmpty()
            }?.let { details ->
                cultivationServiceTestResultDetailRepository.saveAll(details)
            }
        }


        antibiogramServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent { antibiogram ->
            modelMapper.map(param.antibiogram, antibiogram)
            antibiogramServiceTestResultDetailRepository.softDeleteAllByAntibiogramId(antibiogram.id!!)

            param.antibiogram?.details?.map { detail ->
                modelMapper.map(detail, AntibiogramServiceTestResultDetail::class.java).apply {
                    antibiogramId = antibiogram.id
                }
            }?.takeIf { details ->
                details.isNotEmpty()
            }?.let { details ->
                antibiogramServiceTestResultDetailRepository.saveAll(details)
            }
        }

        return findDetailByRegisterOrderNumber(registerOrderNumber, serviceId)
    }


    @Transactional
    fun confirmResult(registerOrderNumber: String, serviceId: UUID) {
        validationByRegisterOrderNumber(registerOrderNumber)
        validationByServiceId(serviceId)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.CONFIRMED

        val microObservation = microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).orElseThrow {
            NotFoundException(
                "microObservation.notFound", "microObservation not found"
            )
        }
        microObservation.status = ServiceResultTestStatus.CONFIRM

        val cultivation = cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).orElseThrow {
            NotFoundException(
                "cultivation.notFound", "cultivation not found"
            )
        }
        cultivation.status = ServiceResultTestStatus.CONFIRM

        val antibiogram = antibiogramServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).orElseThrow {
            NotFoundException(
                "microObservation.notFound", "microObservation not found"
            )
        }
        antibiogram.status = ServiceResultTestStatus.CONFIRM
    }

    @Transactional
    fun deliveryResult(registerOrderNumber: String) {
        validationByRegisterOrderNumber(registerOrderNumber)
        val serviceResultHeader = clsServiceResultHeaderService.findFirstByRegisterOrderNumber(registerOrderNumber)

        microObservationServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }.let { allConfirmed ->
                if (!allConfirmed) {
                    throw OperationException("service.allConfirmed", "All service of register not confirmed")
                }
            }

        cultivationServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }.let { allConfirmed ->
                if (!allConfirmed) {
                    throw OperationException("service.allConfirmed", "All service of register not confirmed")
                }
            }

        antibiogramServiceTestResultRepository.findAllByResultHeaderId(serviceResultHeader.id!!)
            .all { it.status == ServiceResultTestStatus.CONFIRM }.let { allConfirmed ->
                if (!allConfirmed) {
                    throw OperationException("service.allConfirmed", "All service of register not confirmed")
                }
            }
        serviceResultHeader.status = ClsServiceResultHeaderStatus.COMPLETE
        if (serviceResultHeader.deptService == null)
            serviceResultHeader.deptService = requestUtils.getDepartmentId()
        serviceResultHeader.signedBy = requestUtils.getEmployeeId()
        serviceResultHeader.signedAt = LocalDateTime.now()

        eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerOrderId!!))
    }
}