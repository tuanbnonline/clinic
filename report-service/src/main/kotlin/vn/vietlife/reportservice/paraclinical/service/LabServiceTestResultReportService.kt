package vn.vietlife.reportservice.paraclinical.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.reportservice.paraclinical.dto.serviceresult.RoutineTestResult
import vn.vietlife.reportservice.paraclinical.repository.LabJdbcClient
import vn.vietlife.utils.exception.NotFoundException
import java.util.UUID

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
        val specimen =
            labJdbcClient.findFirstSpecimenByRegisterOrderId(printResultHeader.registerOrderId!!).orElseThrow {
                NotFoundException(
                    "specimen.notFound",
                    "No specimen found with registerOrderId ${printResultHeader.registerOrderId}"
                )
            }
        modelMapper.map(specimen, dto)
        dto.serviceParameters = labJdbcClient.findAllRoutineServiceTestResultAllByResultHeaderId(resultHeaderId)
        return dto
    }
}