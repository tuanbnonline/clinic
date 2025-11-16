package vn.vietlife.paraclinicalservice.lab.pathology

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
import vn.vietlife.paraclinicalservice.lab.entity.PathologyServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.PathologyPrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.FileClient
import java.util.*

@Service
class PathologyServiceTestResultService(
    val serviceTestResultRepository: PathologyServiceTestResultRepository,
    eventPublisher: ApplicationEventPublisher,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    specimenService: SpecimenService,
    modelMapper: ModelMapper,
    fileClient: FileClient,
    requestUtils: RequestUtils,
) : AbstractServiceTestResultService(
    eventPublisher,
    labServiceResultHeaderService,
    specimenService,
    modelMapper,
    fileClient,
    requestUtils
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

    fun findByResultHeaderIdAndServiceId(resultHeaderId: UUID, serviceId: UUID): AbstractServiceTestResult {
        return serviceTestResultRepository.findByResultHeaderIdAndServiceId(resultHeaderId, serviceId)
            .orElseThrow {
                SERVICE_TEST_RESULT_NOT_FOUND
            }
    }

    fun findDetailByResultHeaderIdAndServiceId(
        resultHeaderId: UUID,
        serviceId: UUID
    ): PathologyResultHeaderResponse {

        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, PathologyResultHeaderResponse::class.java)

        val pathologyServiceTestResult = findByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
        modelMapper.map(pathologyServiceTestResult, dto)

        return dto
    }

    @Transactional
    fun save(
        resultHeaderId: UUID,
        serviceId: UUID,
        param: PathologyServiceResultHeaderRequest,
        resultHeaderAttachFile: List<MultipartFile>?
    ) {
        val serviceResultHeader = saveResultHeader(resultHeaderId, param, resultHeaderAttachFile)

        val pathologyServiceTestResult = findByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
        modelMapper.map(param, pathologyServiceTestResult)
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        val serviceTestResult = findByResultHeaderIdAndServiceId(
            resultHeaderId,
            serviceId
        )
        serviceTestResult.status = ServiceResultTestStatus.CONFIRM
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return serviceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
    }
}