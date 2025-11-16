package vn.vietlife.paraclinicalservice.lab.prenatal_screening

import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening.DoubleServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.prenatal_screening.RiskTestResult
import vn.vietlife.paraclinicalservice.lab.event.DoublePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.feign.AdminClient
import vn.vietlife.utils.feign.FileClient
import java.util.*

@Service
class DoubleServiceTestResultService(
    eventPublisher: ApplicationEventPublisher,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    specimenService: SpecimenService,
    val serviceTestResultRepository: DoubleServiceTestResultRepository,
    val riskTestResultRepository: RiskTestResultRepository,
    modelMapper: ModelMapper,
    requestUtils: RequestUtils,
    private val adminClient: AdminClient,
    fileClient: FileClient
) : AbstractServiceTestResultService(
    eventPublisher,
    labServiceResultHeaderService,
    specimenService,
    modelMapper,
    fileClient,
    requestUtils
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

    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): AbstractServiceTestResult {
        return serviceTestResultRepository.findByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
            .orElseThrow {
                SERVICE_TEST_RESULT_NOT_FOUND
            }
    }

    fun findDetailByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): DoubleTestResultHeaderResponse {
        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, DoubleTestResultHeaderResponse::class.java)

        val serviceTestResult =findByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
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
        param: DoubleResultHeaderRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {

        val serviceResultHeader = saveResultHeader(resultHeaderId, param, resultHeaderAttachFile)

        val serviceTestResult =findByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        modelMapper.map(param, serviceTestResult)
        riskTestResultRepository.softDeleteAllByTripleDoubleTestId(serviceTestResult.id!!)
        param.risks?.forEach {
            it.tripleDoubleTestId = serviceTestResult.id
        }
        param.risks?.map { modelMapper.map(it, RiskTestResult::class.java) }
            ?.takeIf { it.isNotEmpty() }
            ?.let {
                riskTestResultRepository.saveAll(it)
            }
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceTestResult =findByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return serviceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
    }

}

