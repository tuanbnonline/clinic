package vn.vietlife.paraclinicalservice.lab.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.CultivationStatus
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.service.ParacliResultTemplateService
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.AntibiogramServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.AntibiogramServiceTestResultDetail
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.CultivationServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.CultivationServiceTestResultDetail
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.MicroObservationServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterOrderExecutedEvent
import vn.vietlife.paraclinicalservice.lab.event.RegisterServiceExecutedEvent
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.*

@Service
class MicrobiologyServiceTestService(
    val eventPublisher: ApplicationEventPublisher,
    val specimenService: SpecimenService,
    val labServiceResultHeaderService: LabServiceResultHeaderService,
    val microObservationServiceTestResultRepository: MicroObservationServiceTestResultRepository,
    val cultivationServiceTestResultRepository: CultivationServiceTestResultRepository,
    val antibiogramServiceTestResultRepository: AntibiogramServiceTestResultRepository,
    val antibiogramServiceTestResultDetailRepository: AntibiogramServiceTestResultDetailRepository,
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
    val cultivationServiceTestResultDetailRepository: CultivationServiceTestResultDetailRepository,
    val requestUtils: RequestUtils,
    val fileClient: FileClient,
    val paracliResultTemplateService: ParacliResultTemplateService,
) {


    @EventListener
    fun onMicrobiologyPrescribedServiceEvent(event: MicrobiologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        prescribedServices.forEach {
            val resultHeaderId = it.resultHeaderId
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

    fun findDetailByResultHeaderId(
        resultHeaderId: UUID, serviceId: UUID
    ): MicrobiologyServiceTestResultResponse {


        val serviceResultHeader = labServiceResultHeaderService.findById(resultHeaderId)
        //ANTIBIOGRAM,CULTIVATION,MICRO_OBSERVATION
        val dto = modelMapper.map(serviceResultHeader, MicrobiologyServiceTestResultResponse::class.java)

        dto.attachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.SERVICE_RESULT_HEADER).run {
                data?.map {
                    MicrobiologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }

        dto.imageAttachments =
            fileClient.getByObjectIdAndObjectType(serviceResultHeader.id!!, ObjectType.MICROBIOLOGY).run {
                data?.map {
                    MicrobiologyAttachmentResponse().apply {
                        fileName = it.fileName
                        fileUrl = it.publicUrl
                    }
                } ?: emptyList()
            }

        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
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
        resultHeaderId: UUID,
        serviceId: UUID,
        param: MicrobiologyServiceTestRequest,
        resultHeaderAttachFile: List<MultipartFile>?,
        microObservationImageAttachFile: List<MultipartFile>? //ảnh soi tuoi
    ): MicrobiologyServiceTestResultResponse {

        val serviceResultHeader = labServiceResultHeaderService.findById(resultHeaderId)
        if (resultHeaderAttachFile != null && resultHeaderAttachFile.isNotEmpty()) {
            fileClient.uploadLocalMultipleFiles(
                resultHeaderAttachFile,
                resultHeaderId,
                ObjectType.SERVICE_RESULT_HEADER
            ).run {
                if (status != HttpStatus.OK.value()) throw OperationException(
                    "uploadFileResultHeader.Failed",
                    message ?: ""
                )
            }
        }

        modelMapper.map(param, serviceResultHeader)

        microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            serviceResultHeader.id!!, serviceId
        ).ifPresent {
            modelMapper.map(param.microObservation, it)

            val resultTemplateId = param.microObservation?.resultTemplateId
            if (resultTemplateId != null) {
                //Validate
                paracliResultTemplateService.findById(resultTemplateId)

                val attachments =
                    fileClient.getByObjectIdAndObjectType(resultTemplateId, ObjectType.PARACLI_RESULT_TEMPLATE).run {
                        if (status == HttpStatus.OK.value())
                            return@run data ?: emptyList()
                        throw OperationException(
                            "uploadFileResultHeader.Failed",
                            message ?: ""
                        )
                    }
                if (attachments.isNotEmpty()) {
                    fileClient.copyLocalMultipleFiles(
                        resultTemplateId,
                        ObjectType.PARACLI_RESULT_TEMPLATE,
                        resultHeaderId,
                        ObjectType.MICRO_OBSERVATION_SERVICE_TEST_RESULT
                    ).run {
                        if (status != HttpStatus.OK.value())
                            throw OperationException(
                                "uploadFileResultHeader.Failed",
                                message ?: ""
                            )
                    }
                }
            }

            if (microObservationImageAttachFile != null && microObservationImageAttachFile.isNotEmpty()) {
                fileClient.uploadLocalMultipleFiles(
                    microObservationImageAttachFile,
                    serviceResultHeader.id!!,
                    ObjectType.MICROBIOLOGY
                )
            }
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

        return findDetailByResultHeaderId(resultHeaderId, serviceId)
    }


    @Transactional
    fun confirmResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceResultHeader = labServiceResultHeaderService.findById(resultHeaderId)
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
    fun deliveryResult(resultHeaderId: UUID) {
        val serviceResultHeader = labServiceResultHeaderService.findById(resultHeaderId)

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

        if (serviceResultHeader.registerServiceId == null)
            eventPublisher.publishEvent(RegisterOrderExecutedEvent(serviceResultHeader.registerOrderId!!))
        else
            eventPublisher.publishEvent(RegisterServiceExecutedEvent(serviceResultHeader.registerServiceId!!))
    }
}