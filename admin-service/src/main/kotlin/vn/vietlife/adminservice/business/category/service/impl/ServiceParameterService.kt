package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.repository.ServiceParameterRepository
import vn.vietlife.utils.exception.NotFoundException
import java.util.*

@Service
class ServiceParameterService(
    private val modelMapper: ModelMapper,
    private val serviceParameterRepository: ServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<UUID>, pageable: Pageable): Page<ClsServiceParameter> {
        return serviceParameterRepository.findAllByServiceIdIn(serviceIds, pageable)
    }


    @Transactional
    fun softDeleteAllByIds(ids: List<UUID>) {
        serviceParameterRepository.softDeleteAllByIds(ids)
    }

    fun createOrUpdate(param: List<ClsServiceParameter>): List<ClsServiceParameter> {
        val entities = param.map { modelMapper.map(it, ClsServiceParameter::class.java) }
        return serviceParameterRepository.saveAll(entities)
    }

    fun findById(id: UUID): ClsServiceParameter {
        return serviceParameterRepository.findById(id).orElseThrow {
            NotFoundException("serviceParameter", "")
        }
    }

}