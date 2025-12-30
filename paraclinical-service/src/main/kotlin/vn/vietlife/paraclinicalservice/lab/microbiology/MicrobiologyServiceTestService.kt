package vn.vietlife.paraclinicalservice.lab.microbiology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.core.constant.outpatient.CultivationStatus
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.microbiology.*
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.MicrobiologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.OutpatientClient
import java.util.*

@Service
class MicrobiologyServiceTestService(
    val microObservationServiceTestResultRepository: MicroObservationServiceTestResultRepository,
    val cultivationServiceTestResultRepository: CultivationServiceTestResultRepository,
    val cultivationServiceTestResultDetailRepository: CultivationServiceTestResultDetailRepository,
    val antibiogramServiceTestResultRepository: AntibiogramServiceTestResultRepository,
    val antibiogramServiceTestResultDetailRepository: AntibiogramServiceTestResultDetailRepository,
    eventPublisher: ApplicationEventPublisher,
    specimenService: SpecimenService,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    modelMapper: ModelMapper,
    requestUtils: RequestUtils,
    attachmentService: AttachmentService,
    outpatientClient: OutpatientClient
) : AbstractServiceTestResultService(
    eventPublisher,
    labServiceResultHeaderService,
    specimenService,
    modelMapper,
    attachmentService,
    outpatientClient,
    requestUtils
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

    @EventListener
    fun onMicrobiologyPrescribedServiceDeletedEvent(event: MicrobiologyPrescribedServiceDeletedEvent) {
        val resultHeaderIds = event.prescribedServices.map { it.resultHeaderId!! }
        microObservationServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)

        val cultivationIds =
            cultivationServiceTestResultRepository.findAllByResultHeaderIdIn(resultHeaderIds).map { it.id!! }
        cultivationServiceTestResultDetailRepository.softDeleteAllByCultivationIdIn(cultivationIds)
        cultivationServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)

        val antibiogramIds =
            antibiogramServiceTestResultRepository.findAllByResultHeaderIdIn(resultHeaderIds).map { it.id!! }
        antibiogramServiceTestResultDetailRepository.softDeleteAllByAntibiogramIdIn(antibiogramIds)
        antibiogramServiceTestResultRepository.softDeleteAllByResultHeaderIdIn(resultHeaderIds)

        labServiceResultHeaderService.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }


    fun findDetailByResultHeaderIdAndServiceId(
        resultHeaderId: UUID, serviceId: UUID
    ): MicrobiologyServiceTestResultResponse {

        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, MicrobiologyServiceTestResultResponse::class.java)

        microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).ifPresent {
            dto.microObservation = modelMapper.map(it, MicroObservation::class.java)
            dto.microObservation?.attachments =
                attachmentService.getAllAttachmentByObjectIdAndObjectType(it.id!!, ObjectType.MICRO_OBSERVATION)
        }

        //ANTIBIOGRAM,CULTIVATION,MICRO_OBSERVATION
        cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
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
            resultHeaderId, serviceId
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
        param: MicrobiologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?,
        microObservationImageAttachFile: List<MultipartFile>? //ảnh soi tuoi
    ): ServiceResultHeader {


        microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).ifPresent {
            modelMapper.map(param.microObservation, it)
            //1. Cần xử lý dong này trước, trường hợp khi xóa file củ , upfile mới
            attachmentService.updateMultiAttachment(
                it.id!!,
                ObjectType.MICRO_OBSERVATION,
                param.microObservation?.testResultAttachmentIds
            )
            //2.
            attachmentService.uploadMultiAttachFile(
                it.id!!,
                ObjectType.MICRO_OBSERVATION,
                microObservationImageAttachFile
            )
        }

        cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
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
            resultHeaderId, serviceId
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
        //1. Dòng này nằm đầu tên
        val serviceResultHeader = saveResultHeader(resultHeaderId, param, resultHeaderAttachFile)
        //2. Khong dao nguoc thu tu
        val resultTemplateAttachmentIds = param.microObservation?.resultTemplateAttachmentIds
        if (resultTemplateAttachmentIds != null && resultTemplateAttachmentIds.isNotEmpty())
            attachmentService.copyMultiAttachment(
                resultTemplateAttachmentIds,
                resultHeaderId,
                ObjectType.SERVICE_RESULT_HEADER
            )
        return serviceResultHeader
    }

    @Transactional
    fun saveTemporarily(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: MicrobiologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?,
        microObservationImageAttachFile: List<MultipartFile>?
    ) {
        val serviceResultHeader =
            save(resultHeaderId, serviceId, param, resultHeaderAttachFile, microObservationImageAttachFile)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PROCESSING
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val microObservation = microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).orElseThrow {
            SERVICE_TEST_RESULT_NOT_FOUND
        }
        microObservation.status = ServiceResultTestStatus.CONFIRM

        val cultivation = cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).orElseThrow {
            SERVICE_TEST_RESULT_NOT_FOUND
        }
        cultivation.status = ServiceResultTestStatus.CONFIRM

        val antibiogram = antibiogramServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).orElseThrow {
            SERVICE_TEST_RESULT_NOT_FOUND
        }
        antibiogram.status = ServiceResultTestStatus.CONFIRM
    }

    override fun cancelConfirmationServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val microObservation = microObservationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).orElseThrow {
            SERVICE_TEST_RESULT_NOT_FOUND
        }
        microObservation.status = ServiceResultTestStatus.DRAFT

        val cultivation = cultivationServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).orElseThrow {
            SERVICE_TEST_RESULT_NOT_FOUND
        }
        cultivation.status = ServiceResultTestStatus.DRAFT

        val antibiogram = antibiogramServiceTestResultRepository.findByResultHeaderIdAndServiceId(
            resultHeaderId, serviceId
        ).orElseThrow {
            SERVICE_TEST_RESULT_NOT_FOUND
        }
        antibiogram.status = ServiceResultTestStatus.DRAFT
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return listOf(
            microObservationServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId),
            cultivationServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId),
            antibiogramServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
        ).all { results ->
            results.all { it.status == ServiceResultTestStatus.CONFIRM }
        }
    }

    override fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): AbstractServiceTestResult {
        throw OperationException("method.notSupport", "Không hổ trợ")
    }

}