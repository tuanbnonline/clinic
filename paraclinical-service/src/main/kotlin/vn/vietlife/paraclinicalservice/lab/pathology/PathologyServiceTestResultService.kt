package vn.vietlife.paraclinicalservice.lab.pathology

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.cytology.CytologyServiceTestResultRequest
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.CytologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.PathologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.PathologyPrescribedServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.PathologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.shared.ResultCancelReasonRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import java.util.*

@Service
class PathologyServiceTestResultService(
    val serviceTestResultRepository: PathologyServiceTestResultRepository,
    resultCancelReasonRepository: ResultCancelReasonRepository,
    eventPublisher: ApplicationEventPublisher,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    specimenService: SpecimenService,
    modelMapper: ModelMapper,
    attachmentService: AttachmentService,
    requestUtils: RequestUtils,
    outpatientClient: OutpatientClient
) : AbstractServiceTestResultService(
    eventPublisher,
    labServiceResultHeaderService,
    specimenService,
    modelMapper,
    attachmentService,
    outpatientClient,
    requestUtils,
    resultCancelReasonRepository
) {
    @EventListener
    fun onPathologyServicePrescribedEvent(event: PathologyPrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        prescribedServices.map {
            modelMapper.map(it, PathologyServiceTestResult::class.java).apply {
                resultHeaderId = it.resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            serviceTestResultRepository.saveAll(it)
        }
    }

    @EventListener
    fun onPathologyPrescribedServiceDeletedEvent(event: PathologyPrescribedServiceDeletedEvent) {
        val resultHeaderIds = event.prescribedServices.map { it.resultHeaderId!! }
        serviceTestResultRepository.softDeleteByResultHeaderIdIn(resultHeaderIds)
        labServiceResultHeaderService.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }


    override fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): AbstractServiceTestResult {
        return serviceTestResultRepository.findByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
            .orElseThrow {
                SERVICE_TEST_RESULT_NOT_FOUND
            }
    }

    fun findDetailByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): PathologyServiceTestResultResponse {

        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, PathologyServiceTestResultResponse::class.java)

        val pathologyServiceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        modelMapper.map(pathologyServiceTestResult, dto)

        return dto
    }

    @Transactional
    fun save(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: PathologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ): ServiceResultHeader {
        val pathologyServiceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        modelMapper.map(param, pathologyServiceTestResult)

        return saveResultHeader(resultHeaderId, param, resultHeaderAttachFile)
    }

    @Transactional
    fun saveTemporarily(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: PathologyServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {
        val serviceResultHeader = save(resultHeaderId, serviceId, param, resultHeaderAttachFile)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PROCESSING
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return serviceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
    }

    @Transactional
    fun rereleaseResult(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: PathologyServiceTestResultRequest,
        attachFiles: List<MultipartFile>?
    ): UUID {
        val serviceResultHeader = super.rereleaseResult(resultHeaderId, param, attachFiles)
        val newServiceTestResult = PathologyServiceTestResult().apply {
            this@apply.resultHeaderId = serviceResultHeader.id!!
            this@apply.serviceId = serviceId
            status = ServiceResultTestStatus.CONFIRM
        }
        modelMapper.map(param, newServiceTestResult)
        serviceTestResultRepository.save(newServiceTestResult)
        return serviceResultHeader.id!!
    }
}