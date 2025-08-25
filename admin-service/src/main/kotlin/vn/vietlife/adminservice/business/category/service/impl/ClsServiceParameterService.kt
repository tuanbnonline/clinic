package vn.vietlife.adminservice.business.category.service.impl

import org.modelmapper.ModelMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.ClsServiceParameter
import vn.vietlife.adminservice.business.category.repository.ClsServiceParameterRepository
import java.util.*

@Service
class ClsServiceParameterService(
    private val modelMapper: ModelMapper,
    private val clsServiceParameterRepository: ClsServiceParameterRepository
) {
    fun findAllByServiceIdIn(serviceIds: Collection<UUID>): List<ClsServiceParameter> {
        return clsServiceParameterRepository.findAllByServiceIdIn(serviceIds)
    }

    fun softDeleteAllByIds(ids: List<UUID>) {
        clsServiceParameterRepository.softDeleteAllByIds(ids)
    }

    fun create(param: List<ClsServiceParameter>): List<ClsServiceParameter> {
        val entities = param.map { modelMapper.map(it, ClsServiceParameter::class.java) }
        return clsServiceParameterRepository.saveAll(entities)
    }

}