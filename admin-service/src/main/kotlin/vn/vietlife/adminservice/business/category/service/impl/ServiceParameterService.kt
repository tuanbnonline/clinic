package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.ServiceParameterTypeDataRequest
import vn.vietlife.adminservice.business.category.dto.response.ServiceParameterTypeDataProjection
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.repository.ServiceParameterRepository
import vn.vietlife.utils.exception.NotFoundException
import java.util.*

@Service
class ServiceParameterService(
    @param:Qualifier("modelMapperSkipNull")
    private val modelMapper: ModelMapper,
    private val serviceParameterRepository: ServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<UUID>, pageable: Pageable): Page<ClsServiceParameter> {
        return serviceParameterRepository.findAllByServiceIdIn(serviceIds, pageable)
    }

    fun findAllByServiceIdOrderByOrderNumLastNull(serviceId: UUID, pageable: Pageable): Page<ClsServiceParameter> {
        return serviceParameterRepository.findAllByServiceIdOrderByOrderNumLastNull(serviceId, pageable)
    }

    @Transactional
    fun softDeleteAllByIds(ids: List<UUID>) {
        serviceParameterRepository.softDeleteAllByIds(ids)
    }

    @Transactional
    fun createOrUpdate(param: ClsServiceParameter): ClsServiceParameter {
        val entity =
            serviceParameterRepository.findByServiceIdAndParameterCode(param.serviceId!!, param.parameterCode!!)
                .orElse(
                    ClsServiceParameter()
                )
        modelMapper.map(param, entity)
        return serviceParameterRepository.save(entity)
    }

    fun getById(id: UUID): ClsServiceParameter {
        return serviceParameterRepository.findById(id).orElseThrow {
            NotFoundException("serviceParameter", "")
        }
    }

    fun getAllById(ids: List<UUID>): List<ClsServiceParameter> {
        return serviceParameterRepository.findAllById(ids)
    }

    fun getAllTypeDataByUnnestParameterIdAndServiceIdIn(
        param: ServiceParameterTypeDataRequest
    ): List<ServiceParameterTypeDataProjection> {
        return serviceParameterRepository.findAllTypeDataByUnnestParameterIdAndServiceIdIn(
            param.parameterIds!!,
            param.serviceIds!!
        )
    }


}