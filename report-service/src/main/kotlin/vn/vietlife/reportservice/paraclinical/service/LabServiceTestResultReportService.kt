package vn.vietlife.reportservice.paraclinical.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.RoutineServiceTestResult
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.RoutineTestResult
import vn.vietlife.reportservice.paraclinical.repository.LabJdbcClient
import vn.vietlife.utils.exception.NotFoundException
import java.util.UUID
import kotlin.collections.component1
import kotlin.collections.component2

@Service
class LabTestResultReportService(
    val labJdbcClient: LabJdbcClient,
    val modelMapper: ModelMapper
) {

    fun findRoutineTestResultByResultHeaderId(resultHeaderId: UUID): RoutineTestResult {
        val printResultHeader = labJdbcClient.findPrintResultHeaderByResultHeaderId(resultHeaderId).orElseThrow {
            NotFoundException("resultHeaderFound", "No results header found with id $resultHeaderId")
        }
        val dto = modelMapper.map(printResultHeader, RoutineTestResult::class.java)
        val serviceParameterTestResults =
            labJdbcClient.findAllRoutineServiceTestResultAllByResultHeaderId(resultHeaderId)

        val serviceParameterTestResultMap = serviceParameterTestResults.groupBy { it.serviceId }

        dto.serviceParameters = serviceParameterTestResultMap.map { (serviceId, items) ->
            val head = items.first()
            if (head.testParameter == false) {
                head
            } else {
                val testResult = RoutineServiceTestResult(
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
                testResult.serviceParameters=testResult.serviceParameters?.sortedWith(compareBy(nullsLast()) { it.orderNum })
                testResult
            }
        }
        return dto
    }
}