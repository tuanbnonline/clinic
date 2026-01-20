package vn.vietlife.paraclinicalservice.lab.prenatal_screening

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
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.PathologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening.DoubleServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening.RiskTestResult
import vn.vietlife.paraclinicalservice.lab.event.DoublePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.pathology.PathologyServiceTestResultRequest
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.shared.ResultCancelReasonRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import java.util.*

@Service
class DoubleServiceTestResultService(
    eventPublisher: ApplicationEventPublisher,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    specimenService: SpecimenService,
    val serviceTestResultRepository: DoubleServiceTestResultRepository,
    val riskTestResultRepository: RiskTestResultRepository,
    resultCancelReasonRepository: ResultCancelReasonRepository,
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
    requestUtils,
    resultCancelReasonRepository
) {
    @EventListener
    fun onDoubleServicePrescribedEvent(event: DoublePrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices

        prescribedServices.map {
            modelMapper.map(it, DoubleServiceTestResult::class.java).apply {
                resultHeaderId = it.resultHeaderId
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            serviceTestResultRepository.saveAll(it)
        }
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

    fun findDetailByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): DoubleServiceTestResultResponse {
        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, DoubleServiceTestResultResponse::class.java)

        val serviceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        modelMapper.map(serviceTestResult, dto)

        dto.risks = riskTestResultRepository.findAllByTripleDoubleTestId(serviceTestResult.id!!).map {
            modelMapper.map(it, RiskTestResultItem::class.java)
        }

        return dto
    }

    @Transactional
    fun save(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: DoubleServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ): ServiceResultHeader {
        val serviceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        modelMapper.map(param, serviceTestResult)
        riskTestResultRepository.softDeleteAllByTripleDoubleTestId(serviceTestResult.id!!)
        param.risks?.map {
            modelMapper.map(it, RiskTestResult::class.java).apply {
                tripleDoubleTestId = serviceTestResult.id
            }
        }
            ?.takeIf { it.isNotEmpty() }
            ?.let {
                riskTestResultRepository.saveAll(it)
            }

        return saveResultHeader(resultHeaderId, param, resultHeaderAttachFile)
    }

    @Transactional
    fun saveTemporarily(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: DoubleServiceTestResultRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {
        val serviceResultHeader = save(resultHeaderId, serviceId, param, resultHeaderAttachFile)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PROCESSING
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceTestResult = getServiceTestResultByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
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
        param: DoubleServiceTestResultRequest,
        attachFiles: List<MultipartFile>?
    ): UUID {
        val serviceResultHeader = super.rereleaseResult(resultHeaderId, param, attachFiles)
        val newServiceTestResult = DoubleServiceTestResult().apply {
            this@apply.resultHeaderId = serviceResultHeader.id!!
            this@apply.serviceId = serviceId
            status = ServiceResultTestStatus.CONFIRM
        }
        modelMapper.map(param, newServiceTestResult)
        serviceTestResultRepository.save(newServiceTestResult)

        param.risks?.map {
            modelMapper.map(it, RiskTestResult::class.java).apply {
                tripleDoubleTestId = newServiceTestResult.id
            }
        }?.takeIf {
            it.isNotEmpty()
        }?.let {
            riskTestResultRepository.saveAll(it)
        }

        return serviceResultHeader.id!!
    }
}

