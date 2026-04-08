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
import vn.vietlife.core.constant.paraclinical.ResultSource
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.business.shared.AttachmentService
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import vn.vietlife.paraclinicalservice.lab.entity.RoutineServiceTestResult
import vn.vietlife.paraclinicalservice.lab.event.Lis2LabTestResultEvent
import vn.vietlife.paraclinicalservice.lab.event.RoutineServiceDeletedEvent
import vn.vietlife.paraclinicalservice.lab.event.RoutineServiceExecuteEvent
import vn.vietlife.paraclinicalservice.lab.shared.AbstractServiceTestResultService
import vn.vietlife.paraclinicalservice.lab.shared.ResultCancelReasonRepository
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenService
import vn.vietlife.paraclinicalservice.lab.specimen.SpecimenTestRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.common.LisClient
import vn.vietlife.utils.feign.common.OutpatientClient
import vn.vietlife.utils.feign.dto.AbnormalFlagTestResultRequest
import vn.vietlife.utils.feign.dto.PatientTestResultFeignRequest
import java.time.LocalDateTime
import java.util.*

@Service
class RoutineServiceTestResultService(
    private val specimenTestRepository: SpecimenTestRepository,
    val routineServiceTestResultJDBCTemplate: RoutineServiceTestResultJDBCTemplate,
    val routineServiceTestResultRepository: RoutineServiceTestResultRepository,
    val lisClient: LisClient,
    val objectMapper: ObjectMapper,
    val adminClient: AdminClient,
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
    @Transactional
    fun onLis2LabTestResultEvent(event: Lis2LabTestResultEvent) {
        val param = objectMapper.readValue(event.json, Lab2LisRoutineResult::class.java)
        //1 barcode co nhieu test, nhieu test service lai in rieng nhieu phieu ket qua
        val resultHeaderMap =
            serviceResultHeaderService.findAllResultHeaderIdByBarcode(param.barcode).associateBy { it.id!! }
        val resultHeaderIds = resultHeaderMap.keys
        val serviceTestResults = routineServiceTestResultRepository.findAllByResultHeaderIdIn(resultHeaderIds)
        val paramMap = param.testResults!!.associateBy { it.parameterId }
        serviceTestResults.forEach { entity ->
            paramMap[entity.parameterId]?.let {
                modelMapper.map(it, entity)
                resultHeaderMap[entity.resultHeaderId]?.resultSource = ResultSource.LIS
            }
        }
        routineServiceTestResultRepository.saveAll(serviceTestResults)
    }

    fun getAllByResultHeaderIdIn(resultHeaderIds: List<UUID>) = routineServiceTestResultRepository.findAllByResultHeaderIdIn(resultHeaderIds)
    fun saveRoutineServiceTestResults(routineServiceTestResults: List<RoutineServiceTestResult>) =
        routineServiceTestResultRepository.saveAll(routineServiceTestResults)

    @EventListener
    fun onRoutineServiceExecuteEvent(event: RoutineServiceExecuteEvent) {
        val prescribedServices = event.prescribedServices
        val resultHeaderIdMap = prescribedServices.associate { it.serviceId to it.resultHeaderId }
        prescribedServices.groupBy { it.separatePrint }.map { entry ->
            // Khi đã gom nhóm thì tạo ra 2 List<SpecimenTest> -> 1 list separatePrint=true & 1 list separatePrint=false
//            val separatePrint = entry.key
            val group = entry.value
            val concatSidAndServiceIdList = group.map { "${it.sid}${it.serviceId}" }
            specimenTestRepository.findAllByConcatSidAndServiceIdIn(concatSidAndServiceIdList)
        }.flatten().map {
            RoutineServiceTestResult().apply {
                resultHeaderId = resultHeaderIdMap[it.serviceId]
                serviceId = it.serviceId
                parameterId = it.parameterId
                typeData = it.typeData
                unit = it.unit
                referenceRange = it.referenceRange
                status = ServiceResultTestStatus.DRAFT
            }
        }.let { testResults ->
            val sidResultHeaderMap = prescribedServices.associate { it.sid to it.resultHeaderId }
            val analyzerSidMap =
                specimenService.findAllBySidIn(sidResultHeaderMap.keys).filter { it.labAnalyzerId != null }
                    .associate { it.labAnalyzerId!! to sidResultHeaderMap[it.sid] }
            if (analyzerSidMap.isNotEmpty()) {
                val resultHeaderAnalyzerMap = adminClient.getAllMachineById(analyzerSidMap.keys).run {
                    if (status != HttpStatus.OK.value()) throw OperationException(
                        "adminClient.getAllMachineById.failed", "Có lỗi lấy thông tin máy xét nghiệm."
                    )
                    data
                }?.associate { analyzerSidMap[it.id] to it.code }
                testResults.forEach {
                    it.labAnalyzerCode = resultHeaderAnalyzerMap?.get(it.resultHeaderId)
                }
            }
            routineServiceTestResultRepository.saveAll(testResults)
        }
    }

    fun getAnalyzerCodeByAnalyzerId(analyzerId: UUID): String? {
        return adminClient.getMachineById(analyzerId).run {
            if (status != HttpStatus.OK.value()) throw OperationException(
                "adminClient.getAllMachineById.failed", "Có lỗi lấy thông tin máy xét nghiệm."
            )
            data
        }?.code
    }

    @EventListener
    fun onRoutinePrescribedServiceDeletedEvent(event: RoutineServiceDeletedEvent) {
        val resultHeaderIds = event.prescribedServices.map { it.resultHeaderId!! }
        routineServiceTestResultRepository.softDeleteByResultHeaderIdIn(resultHeaderIds)
        serviceResultHeaderService.softDeleteAllByResultHeaderIdIn(resultHeaderIds)
    }

    @Transactional
    fun saveTestResult(
        resultHeaderId: UUID, param: RoutineTestResultRequest, attachFiles: List<MultipartFile>?
    ) {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        if (specimen.labAnalyzerId != param.labAnalyzerId) {
            val analyzerCode = getAnalyzerCodeByAnalyzerId(param.labAnalyzerId!!)
            routineServiceTestResultRepository.softDeleteByResultHeaderIdIn(listOf(resultHeaderId))
            param.testResults?.map { testResult ->
                modelMapper.map(testResult, RoutineServiceTestResult::class.java).apply {
                    this.resultHeaderId = resultHeaderId
                    status = ServiceResultTestStatus.DRAFT
                    labAnalyzerCode = analyzerCode
                }
            }?.takeIf { it.isNotEmpty() }?.let {
                routineServiceTestResultRepository.saveAll(it)
            }
            specimen.labAnalyzerId = param.labAnalyzerId
        } else {
            val testResultMap = param.testResults?.filter {
                it.status != ServiceResultTestStatus.CONFIRM && it.resultValue != null
            }?.associateBy { it.testId!! }
            if (testResultMap?.keys?.isNotEmpty() == true) {
                val routineServiceTestResults = routineServiceTestResultRepository.findAllByIdIn(testResultMap.keys)
                routineServiceTestResults.forEach {
                    it.resultValue = testResultMap[it.id]?.resultValue
                }
            }
        }

        saveResultHeader(resultHeaderId, param, attachFiles)
        serviceResultHeader.status = ClsServiceResultHeaderStatus.PENDING_RESULT
    }

    fun getResultHeaderByResultHeaderId(
        resultHeaderId: UUID
    ): RoutineResultHeaderResponse {
        val resultHeader = getResultHeader(resultHeaderId)
        val dto = modelMapper.map(resultHeader, RoutineResultHeaderResponse::class.java)
        dto.labAnalyzerId = specimenService.findByRegisterOrderId(resultHeader.registerOrderId!!).labAnalyzerId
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
    fun updateStatusTestResult(
        resultHeaderId: UUID,
        param: RoutineTestResultRequest,
    ): List<RoutineTestResultProjection> {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val testResults = param.testResults!!

        val patient =
            serviceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)

        val refRanges = lisClient.getRefRangeServiceParameter(
            PatientTestResultFeignRequest().apply {
                age = patient.getAge()
                sex = patient.getSex()
                labAnalyzerId = param.labAnalyzerId
                this.testResults = testResults.map {
                    AbnormalFlagTestResultRequest().apply {
                        serviceId = it.serviceId
                        parameterId = it.parameterId
                        resultValue = it.resultValue
                    }
                }
            }).run {
            if (status == HttpStatus.OK.value()) data!! else emptyList()
        }
        val refMap = refRanges.associateBy { "${it.serviceId}${it.parameterId}" }
        val testResultMap = testResults.associateBy { it.testId }

        //TRUONG HOP THAY DOI MAY XN Đã Save
        val isAllNotNull = testResults.all { it.testId != null }
        if (isAllNotNull) {
            val routineTestResults =
                routineServiceTestResultRepository.findAllByIdIn(testResultMap.keys as Collection<UUID>)
            if (serviceResultHeader.status != ClsServiceResultHeaderStatus.CANCEL)
                routineTestResults.forEach {
//                    if (it.status == ServiceResultTestStatus.CONFIRM)
//                        throw OperationException(
//                            "routine.updateStatusTestResult",
//                            "Không thể cập nhật kết quả đã xác nhận."
//                        )
                    val key = "${it.serviceId}${it.parameterId}"
                    it.apply {
                        val rValue = testResultMap[it.id]?.resultValue
                        if (rValue != null && rValue.trim().isNotEmpty()) {
                            resultValue = rValue
                            abnormalFlag = refMap[key]?.abnormalFlag
                        }
                        status = param.status
                    }
                }

            val serviceIdParameterIdList = testResults.map {
                if (it.parameterId != null) "${it.serviceId}${it.parameterId}"
                else it.serviceId.toString()
            }

            val specimen = specimenService.findByRegisterOrderId(serviceResultHeader.registerOrderId!!)

            val specimenTests = specimenTestRepository.findAllBySidAndConcatServiceIdAndParameterIdIn(
                specimen.sid!!, serviceIdParameterIdList
            )
            specimenTests.forEach {
                it.resultAt = LocalDateTime.now()
                it.status = if (param.status == ServiceResultTestStatus.CONFIRM)
                    SpecimenTestStatus.CONFIRM
                else SpecimenTestStatus.DRAFT
            }
        }

        val specimenTests = specimenTestRepository.findAllById(testResults.mapNotNull { it.specimenTestId })
        val specimenTestMap = testResults.associateBy { it.specimenTestId }
        specimenTests.forEach {
            it.labAnalyzerId = specimenTestMap[it.id]?.labAnalyzerId
        }

        testResults.forEach {
            val key = "${it.serviceId}${it.parameterId}"
            it.abnormalFlag = refMap[key]?.abnormalFlag
        }
        return testResultMap.values.toList()
    }

    fun getAllTestResultByResultHeaderId(resultHeaderId: UUID): List<RoutineTestResultProjection> {
        return routineServiceTestResultJDBCTemplate.findAllByResultHeaderId(resultHeaderId)
    }

    @Transactional
    fun rereleaseResult(
        resultHeaderId: UUID, param: RoutineTestResultRequest, attachFiles: List<MultipartFile>?
    ): UUID {
        val serviceResultHeader = super.rereleaseResult(resultHeaderId, param, attachFiles)
        val testResults = param.testResults!!

        val labAnalyzerCode = param.labAnalyzerId?.let {
            getAnalyzerCodeByAnalyzerId(it)
        }
        val newTestResult = mutableListOf<RoutineServiceTestResult>()
        testResults.forEach {
            newTestResult.add(modelMapper.map(it, RoutineServiceTestResult::class.java).apply {
                this@apply.resultHeaderId = serviceResultHeader.id!!
                status = ServiceResultTestStatus.CONFIRM
                this@apply.labAnalyzerCode = labAnalyzerCode
            })
        }
        routineServiceTestResultRepository.saveAll(newTestResult)

        return serviceResultHeader.id!!

    }

    fun getAllRefParameterByResultHeaderIdAndLabAnalyzerId(
        resultHeaderId: UUID,
        labAnalyzerId: UUID
    ): List<RoutineTestResultProjection> {
        val serviceResultHeader = getServiceResultHeaderByResultHeaderId(resultHeaderId)
        val patient =
            serviceResultHeaderService.findPatientDTOByRegisterOrderId(serviceResultHeader.registerOrderId!!)
        val testResults = routineServiceTestResultRepository.findAllByResultHeaderId(resultHeaderId)
        val serviceIds = testResults.map { it.serviceId!! }.toSet()
        val serviceMap = adminClient.findAllServiceDetailByIdIn(serviceIds).run {
            if (status != HttpStatus.OK.value())
                throw OperationException("adminClient.findAllServiceDetailByIdIn", "Có lỗi lấy thông tin dịch vụ.")
            data
        }?.associateBy { it.id!! }
        return lisClient.getAllRefRangePatientByLabAnalyzerIdAndServiceIds(
            labAnalyzerId,
            patient.getSex()!!,
            patient.getAge()!!,
            serviceIds
        ).run {
            if (status != HttpStatus.OK.value()) throw OperationException(
                "lisClient.getAllRefRangePatientByLabAnalyzerIdAndServiceIds.failed",
                "Có lỗi lấy thông tin chỉ tiêu"
            )
            data
        }?.map {
            modelMapper.map(it, RoutineTestResultProjection::class.java).apply {
                status = ServiceResultTestStatus.DRAFT
                val service = serviceMap?.get(it.serviceId)
                serviceCode = service?.code
                serviceName = service?.name
            }
        } ?: emptyList()
    }
}
