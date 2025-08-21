package vn.vld.business.system

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.utils.feign.AdminClient
import vn.vld.business.system.entity.ServiceRefRange
import vn.vld.business.system.ref_range.CreateOrUpdateServiceParameter
import vn.vld.business.system.ref_range.ServiceRefRangeRepository

@Service
class ServiceParameterService(
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
    val serviceRefRangeRepository: ServiceRefRangeRepository
) {
    fun createOrUpdate(param: List<CreateOrUpdateServiceParameter>) {
        val serviceParameters = mutableListOf<Map<String, Any>>()
        val serviceRefRanges = mutableListOf<ServiceRefRange>()
        param.forEach {
            serviceParameters.add(
                mapOf(
                    it::serviceId.name to it::serviceId,
                    it::servicesCode.name to it::servicesCode,
                    it::parameterId.name to it::parameterId,
                    it::parameterCode.name to it::parameterCode
                )
            )
            val serviceRefRange = modelMapper.map(it, ServiceRefRange::class.java)
            serviceRefRanges.add(serviceRefRange)
        }
        adminClient.createServiceParameter(serviceParameters)
        serviceRefRangeRepository.saveAll(serviceRefRanges)

    }
}