package vn.vietlife.paraclinicalservice.lab.routine

import com.fasterxml.jackson.databind.ObjectMapper
import org.modelmapper.ModelMapper
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.event.EventListener
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.ServiceResultTestStatus
import vn.vietlife.core.constant.outpatient.SpecimenTestStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.RoutineServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.Lis2LabTestResultEvent
import vn.vietlife.paraclinicalservice.lab.event.RoutinePrescribedServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.RoutinePrescribedServiceEvent
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.shared.ResultCancelReasonRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.LisClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.ServiceParameterFeignRequest
import java.time.LocalDateTime
import java.util.*

@Service
class RoutineServiceTestResultService(
    private val specimenTestRepository: SpecimenTestRepository,
    val routineServiceTestResultJDBCTemplate: RoutineServiceTestResultJDBCTemplate,
    val routineServiceTestResultRepository: RoutineServiceTestResultRepository,
    val lisClient: LisClient,
    val objectMapper: ObjectMapper,
    specimenService: SpecimenService,
    eventPublisher: ApplicationEventPublisher,
    labServiceResultHeaderService: LabServiceResultHeaderService,
    resultCancelReasonRepository: ResultCancelReasonRepository,
    attachmentService: AttachmentService,
    requestUtils: RequestUtils,
    modelMapper: ModelMapper,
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
    fun searchTestResult(
        searchModel: RoutineTestResultLabSearch, pageable: Pageable
    ): Page<RoutineTestResultSearchResponse> {
        return routineServiceTestResultRepository.searchTestResult(searchModel, pageable)
    }

    //Tu Lis-service TRA DU LIEU ve
    @EventListener
    fun onLis2ClsTestResultEvent(event: Lis2LabTestResultEvent) {
        val param = objectMapper.readValue(event.json, Lab2LisRoutineResult::class.java)
        //1 barcode co nhieu test, 1 test service lai in rieng nhieu phieu ket qua
        val serviceResultHeaderIds = labServiceResultHeaderService.findAllResultHeaderIdByBarcode(param.barcode)
        val serviceTestResults = routineServiceTestResultRepository.findAllByResultHeaderIdIn(serviceResultHeaderIds)
        val paramMap = param.testResults?.associateBy { it.parameterId }
        serviceTestResults.forEach { entity ->
            paramMap?.get(entity.parameterId)?.let {
                modelMapper.map(it, entity)
            }
        }
        routineServiceTestResultRepository.saveAll(serviceTestResults)
    }

    @EventListener
    fun onHBUPrescribedServiceEvent(event: RoutinePrescribedServiceEvent) {
        val prescribedServices = event.prescribedServices
        val resultHeaderIdMap = prescribedServices.associate { it.serviceId to it.resultHeaderId }
        prescribedServices.groupBy { it.separatePrint }.forEach {

        }
        prescribedServices.groupBy { it.separatePrint }.map { entry ->
            // Khi đã gom nhóm thì tạo ra 2 List<SpecimenTest> -> 1 list separatePrint=true & 1 list separatePrint=false
//            val separatePrint = entry.key
            val group = entry.value
            val concatSidAndServiceIdList = group.map { "${it.sid}${it.serviceId}" }
            specimenTestRepository.findAllByConcatSidAndServiceIdIn(concatSidAndServiceIdList)
        }.flatMap { it }.map { specimenTest ->
            modelMapper.map(specimenTest, RoutineServiceTestResult::class.java).apply {
                id = null
                resultHeaderId = resultHeaderIdMap[specimenTest.serviceId]
                status = ServiceResultTestStatus.DRAFT
            }
        }.let {
            routineServiceTestResultRepository.saveAll(it)
        }
    }

    @EventListener
    fun onRoutinePrescribedServiceDeletedEvent(event: RoutinePrescribedServiceDeletedEvent) {
        val resultHeaderIds = event.prescribedServices.map { it.resultHeaderId!! }
        routineServiceTestResultRepository.softDeleteByResultHeaderIdIn(resultHeaderIds)
        labServiceResultHeaderService.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }

    @Transactional
    fun saveTestResult(
        resultHeaderId: UUID, param: RoutineTestResultRequest, attachFiles: List<MultipartFile>?
    ) {
        val serviceTestResultParams = param.serviceTestResults?.flatMap {
            if (it.serviceParameters == null) listOf(it)
            else it.serviceParameters!!
        }!!

        val serviceTestResultMap = serviceTestResultParams.filter {
            it.status != ServiceResultTestStatus.CONFIRM && it.resultValue != null
        }.associateBy { it.testId!! }
        val labAnalyzerId = param.serviceTestResults?.firstOrNull()?.labAnalyzerId
        val labAnalyzerCode = labAnalyzerId?.let {
            routineServiceTestResultRepository.findLabAnalyzerCodeAllByLabAnalyzerId(labAnalyzerId).get()
        }


        if (serviceTestResultMap.keys.isNotEmpty()) {
            val hbuServiceTestResults = routineServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)
            hbuServiceTestResults.forEach {
                it.resultValue = serviceTestResultMap[it.id]?.resultValue
                it.labAnalyzerCode = labAnalyzerCode
            }
        }

        val serviceResultHeader = saveResultHeader(resultHeaderId, param, attachFiles)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT

        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        specimen.labAnalyzerId = labAnalyzerId

    }

    fun findTestResultDetailByResultHeaderId(
        resultHeaderId: UUID
    ): RoutineResultHeaderResponse {
        val resultHeaderDTO = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeaderDTO, RoutineResultHeaderResponse::class.java)
        return dto
    }

    override fun confirmServiceTestResult(resultHeaderId: UUID, serviceId: UUID) {
        throw OperationException(
            "routineServiceTestResult.notConfirm", "Xét nghiệm thường quy bỏ qua xác nhận kết quả."
        )
    }

    override fun isAllConfirmed(resultHeaderId: UUID): Boolean {
        return routineServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
            .all { it.status == ServiceResultTestStatus.CONFIRM }
    }

    override fun getServiceTestResultByResultHeaderIdAndServiceId(
        resultHeaderId: UUID, serviceId: UUID
    ): AbstractServiceTestResult {
        throw OperationException("method.notSupport", "Không hổ trợ")
    }


    @Transactional
    fun updateTestStatusServiceParameter(
        resultHeaderId: UUID,
        param: RoutineTestParameterRequest,
    ): List<RoutineServiceParameterTestResultProjection> {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)

        val serviceParameters = param.serviceTestResults.flatMap {
            if (it.serviceParameters == null) listOf(it)
            else it.serviceParameters!!
        }

        val serviceTestResultMap = serviceParameters.associateBy { it.testId!! }

        val hbuServiceTestResults = routineServiceTestResultRepository.findAllByIdIn(serviceTestResultMap.keys)

        val patient =
            labServiceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        val serviceRefRanges = lisClient.getRefRangeServiceParameter(
            RefRangeServiceParameterFeignRequest().apply {
                age = patient.getAge()
                sex = patient.getSex()
                this.serviceParameters = serviceParameters.map {
                    ServiceParameterFeignRequest().apply {
                        serviceId = it.serviceId
                        parameterId = it.parameterId
                        value = it.resultValue
                    }
                }
            }).run {
            if (status == HttpStatus.OK.value()) data!! else emptyList()
        }

        val serviceRefRangeMap = serviceRefRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        if (serviceResultHeader.status != ClsServiceResultHeaderStatus.CANCEL) hbuServiceTestResults.forEach {
            val key = "${it.serviceId}${it.parameterId}"
            it.apply {
                val rValue = serviceTestResultMap[it.id]?.resultValue
                if (rValue != null && rValue.trim().isNotEmpty()) {
                    resultValue = rValue
                    abnormalFlag = serviceRefRangeMap[key]?.abnormalFlag

                }
                status = param.status
            }
        } else {
            serviceParameters.forEach {
                val key = "${it.serviceId}${it.parameterId}"
                it.abnormalFlag = serviceRefRangeMap[key]?.abnormalFlag
            }
        }

        val serviceIdParameterIdList = serviceParameters.map {
            if (it.parameterId != null) "${it.serviceId}${it.parameterId}"
            else it.serviceId.toString()
        }

        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        specimen.labAnalyzerId = param.serviceTestResults.firstOrNull()?.labAnalyzerId

        val specimenTests = specimenTestRepository.findAllBySidAndConcatServiceIdAndParameterIdIn(
            specimen.sid!!, serviceIdParameterIdList
        )
        specimenTests.forEach {
            it.resultAt = LocalDateTime.now()
            it.status = if (param.status == ServiceResultTestStatus.CONFIRM) SpecimenTestStatus.CONFIRM
            else SpecimenTestStatus.DRAFT
        }
        return serviceTestResultMap.values.toList()
    }

    fun findAllTestServiceParameterByResultHeaderId(resultHeaderId: UUID): List<RoutineTestResultResponse> {
        getServiceResultHeaderByResultHeaderId(resultHeaderId)

        val serviceParameterTestResults = routineServiceTestResultJDBCTemplate.findAllByResultHeaderId(resultHeaderId)

        val serviceParameterTestResultMap = serviceParameterTestResults.groupBy { it.serviceId }

        val dto = serviceParameterTestResultMap.map { (serviceId, items) ->
            val head = items.first()
            if (head.testParameter == false) {
                head
            } else {
                val testResult = RoutineTestResultResponse(
                    serviceId = head.serviceId,
                    serviceCode = head.serviceCode,
                    serviceName = head.serviceName,
                    labAnalyzerId = head.labAnalyzerId,
                    testParameter = head.testParameter,
                    serviceParameters = items
                )
                testResult.serviceParameters?.forEach {
                    it.apply {
                        testParameter = false
                        serviceCode = null
                        serviceName = null
                    }
                }
                testResult.serviceParameters =
                    testResult.serviceParameters?.sortedWith(compareBy(nullsLast()) { it.orderNum })
                testResult
            }
        }

        return dto
    }

    @Transactional
    fun rereleaseResult(
        resultHeaderId: UUID,
        param: RoutineTestResultRequest,
        attachFiles: List<MultipartFile>?
    ): UUID {
        val serviceResultHeader = super.rereleaseResult(resultHeaderId, param, attachFiles)

        val serviceParameters = param.serviceTestResults?.flatMap {
            if (it.serviceParameters == null) listOf(it)
            else it.serviceParameters!!
        }

        val labAnalyzerId = param.serviceTestResults?.firstOrNull()?.labAnalyzerId
        val labAnalyzerCode = labAnalyzerId?.let {
            routineServiceTestResultRepository.findLabAnalyzerCodeAllByLabAnalyzerId(labAnalyzerId).get()
        }
        val newTestResult = mutableListOf<RoutineServiceTestResult>()
        serviceParameters?.forEach {
            newTestResult.add(modelMapper.map(it, RoutineServiceTestResult::class.java).apply {
                this@apply.resultHeaderId = serviceResultHeader.id!!
                status = ServiceResultTestStatus.CONFIRM
                this@apply.labAnalyzerCode = labAnalyzerCode
            })
        }
        routineServiceTestResultRepository.saveAll(newTestResult)

        return serviceResultHeader.id!!

    }
}
