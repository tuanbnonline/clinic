package vn.vietlife.business.system.service_parameter

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.business.system.entity.ServiceRefRange
import vn.vietlife.business.system.ref_range.LisServiceParameterRequest
import vn.vietlife.business.system.ref_range.LisServiceParameterResponse
import vn.vietlife.business.system.ref_range.ServiceRefRangeRepository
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

        //Nếu dịch vụ ko có chỉ tiêu chi tiết thì code dùng cho lis là servicesCode
        val serviceParameterRequest = mutableMapOf(
            param::serviceId.name to param.serviceId,
            param::parameterName.name to param.parameterName,
            param::typeData.name to param.typeData,
            param::unit.name to param.unit,
        )
        if (service.testParameter!!)
            serviceParameterRequest["param::parameterCode.name"] = param.parameterCode
        else
            serviceParameterRequest["servicesCode"] = param.parameterCode


        var serviceParameter = if (param.parameterId == null) {
            adminClient.createServiceParameter(listOf(serviceParameterRequest)).run {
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
                if (it.parameterCode == null)
                    parameterCode = it.servicesCode
                parameterName = serviceParameterMap[parameterId]
            }
        }

    }

}