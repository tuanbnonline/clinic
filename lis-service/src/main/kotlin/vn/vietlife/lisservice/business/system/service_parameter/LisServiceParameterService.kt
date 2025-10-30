package vn.vietlife.lisservice.business.system.service_parameter

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.lisservice.business.system.entity.ServiceRefRange
import vn.vietlife.lisservice.business.system.ref_range.LisServiceParameterRequest
import vn.vietlife.lisservice.business.system.ref_range.LisServiceParameterResponse
import vn.vietlife.lisservice.business.system.ref_range.ServiceRefRangeRepository
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.exception.ValidationException
import vn.vietlife.utils.feign.AdminClient
import java.util.UUID

@Service
class LisServiceParameterService(
    val adminClient: AdminClient,
    val modelMapper: ModelMapper,
    val serviceRefRangeRepository: ServiceRefRangeRepository
) {
    fun createOrUpdate(param: LisServiceParameterRequest): LisServiceParameterResponse {
        val service = adminClient.getServiceById(param.serviceId!!).run {
            if (status == HttpStatus.OK.value())
                data!!
            else
                throw NotFoundException("service.notFound", "service.notFound")
        }

        val serviceParameterRequest = mutableMapOf(
            param::serviceId.name to param.serviceId,
            param::parameterCode.name to param.parameterCode,
            param::parameterName.name to param.parameterName,
            param::typeData.name to param.typeData,
            param::unit.name to param.unit,
        )

        var serviceParameter = if (param.parameterId == null) {
            adminClient.createOrUpdateServiceParameter(listOf(serviceParameterRequest)).run {
                if (status == HttpStatus.OK.value()) data!!.first()
                else throw OperationException("serviceParameter.createFailed", "serviceParameter.createFailed")
            }
        } else {
            adminClient.getServiceParameterById(param.parameterId!!).run {
                if (status == HttpStatus.OK.value()) data
                else throw ValidationException("serviceParameter.invalid", "serviceParameter.invalid")
            }
        }

        val optional = serviceRefRangeRepository.findByServiceIdAndParameterId(param.serviceId!!, param.parameterId)
        val serviceRefRange = optional.orElse(ServiceRefRange())
        modelMapper.map(param, serviceRefRange)
        serviceRefRange.parameterId = serviceParameter!!.id!!
        serviceRefRangeRepository.save(serviceRefRange)
        serviceRefRangeRepository.flush()

        val dto = modelMapper.map(serviceRefRange, LisServiceParameterResponse::class.java)
        dto.parameterName = serviceParameter.parameterName
        return dto
    }

    @Transactional
    fun softDeleteByServiceIdAndParameterId(serviceId: UUID, parameterId: UUID) {
        adminClient.softDeleteAllByIds(listOf(parameterId)).run {
            if (status != HttpStatus.OK.value()) throw OperationException("service.notFound", "service.notFound")
        }
        serviceRefRangeRepository.softDeleteServiceParameterByParameterId(serviceId, parameterId)
    }

    fun findAllByServiceId(serviceId: UUID, pageable: Pageable): Page<LisServiceParameterResponse> {
        val serviceParameterMap = adminClient.getAllServiceParameterByServiceIdIn(listOf(serviceId))
            .run {
                if (status == HttpStatus.OK.value()) data.content else throw OperationException(
                    "ServiceParameter.getAllFailed",
                    "ServiceParameter.getAllFailed"
                )
            }.associate { it.id to it.parameterName }
        val page = serviceRefRangeRepository.findAllByServiceId(serviceId, pageable)
        return page.map {
            modelMapper.map(it, LisServiceParameterResponse::class.java).apply {
                parameterName = serviceParameterMap[parameterId]
            }
        }

    }

}