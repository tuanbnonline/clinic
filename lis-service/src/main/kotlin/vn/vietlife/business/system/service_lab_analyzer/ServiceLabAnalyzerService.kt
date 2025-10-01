package vn.vietlife.business.system.service_lab_analyzer

import org.modelmapper.ModelMapper
import org.springframework.data.domain.PageImpl
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import vn.vietlife.business.system.entity.LisServiceLabAnalyzer
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.AdminClient
import java.util.*


@Service
class ServiceLabAnalyzerService(
    private val modelMapper: ModelMapper,
    private val adminClient: AdminClient,
    private val serviceLabAnalyzerRepository: ServiceLabAnalyzerRepository
) {
    fun findAllByLabAnalyzerIdAndServiceId(
        labAnalyzerId: UUID, serviceId: UUID
    ): List<ServiceLabAnalyzerResponse> {
        val labAnalyzer = adminClient.getMachineById(labAnalyzerId).run {
            if (status == HttpStatus.OK.value()) data!! else throw NotFoundException("labAnalyzer.notFound", message!!)
        }

        val serviceParameters = adminClient.getAllServiceParameterByServiceIdIn(listOf(serviceId)).run {
            if (status == HttpStatus.OK.value()) data.content else throw OperationException(
                "findAllByServiceId.failed",
                message!!
            )
        }


        val serviceLabAnalyzers =
            serviceLabAnalyzerRepository.findAllByLabAnalyzerIdAndServiceId(labAnalyzerId, serviceId)

        val serviceLabAnalyzerMap = serviceLabAnalyzers.associateBy { it.parameterId }

        return serviceParameters.map {
            modelMapper.map(it, ServiceLabAnalyzerResponse::class.java).apply {
                id = null
                parameterId = it.id
                this.labAnalyzerId = labAnalyzerId
                labTestCode = serviceLabAnalyzerMap[it.id]?.labTestCode
                labAnalyzerCode = labAnalyzer.codeLis
            }
        }
    }

    fun createOrUpdate(param: List<ServiceLabAnalyzerRequest>) {
        val entities = param.map { modelMapper.map(it, LisServiceLabAnalyzer::class.java) }
        serviceLabAnalyzerRepository.saveAll(entities)
    }

}
