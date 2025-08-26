package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.repository.ClsServiceParameterRepository
import vn.vietlife.utils.exception.NotFoundException
import java.util.*

@Service
class ClsServiceParameterService(
    private val modelMapper: ModelMapper,
    private val clsServiceParameterRepository: ClsServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<UUID>): List<ClsServiceParameter> {
        return clsServiceParameterRepository.findAllByServiceIdIn(serviceIds)
    }

    @Transactional
    fun softDeleteAllByIds(ids: List<UUID>) {
        clsServiceParameterRepository.softDeleteAllByIds(ids)
    }

    fun createOrUpdate(param: List<ClsServiceParameter>): List<ClsServiceParameter> {
        val entities = param.map { modelMapper.map(it, ClsServiceParameter::class.java) }
        return clsServiceParameterRepository.saveAll(entities)
    }

    fun findById(id: UUID): ClsServiceParameter {
        return clsServiceParameterRepository.findById(id).orElseThrow {
            NotFoundException("serviceParameter", "")
        }
    }

}