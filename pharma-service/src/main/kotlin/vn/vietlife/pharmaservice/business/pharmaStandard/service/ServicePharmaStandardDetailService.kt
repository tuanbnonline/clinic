package vn.vietlife.pharmaservice.business.pharmaStandard.service

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.ServicePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.ServicePharmaStandardDetailResponse
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.ServicePharmaStandard
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.ServicePharmaStandardDetail
import vn.vietlife.pharmaservice.business.pharmaStandard.repository.ServicePharmaStandardDetailRepository
import java.util.*

@Service
class ServicePharmaStandardDetailService(
    private val servicePharmaStandardDetailRepository: ServicePharmaStandardDetailRepository,
    private val modelMapper: ModelMapper,
) {
    fun saveAll(
        servicePharmaStandard: ServicePharmaStandard,
        request: ServicePharmaStandardRequest,
    ): List<ServicePharmaStandardDetail> {
        return request.details.map {
            val detail = modelMapper.map(it, ServicePharmaStandardDetail::class.java)
            detail.servicePharmaStandardId = servicePharmaStandard.id
            detail.id = null
            detail
        }.also {
            servicePharmaStandardDetailRepository.saveAll(it)

        }
    }

    fun findByServicePharmaStandardId(id: UUID): List<ServicePharmaStandardDetailResponse> {
        return servicePharmaStandardDetailRepository.findAllByServiceUsageStandardId(id)
    }

    fun deleteAllByServicePharmaStandardId(id: UUID) {
        return servicePharmaStandardDetailRepository.deleteAllByServicePharmaStandardId(id)
    }
}