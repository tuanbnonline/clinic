package vn.vietlife.lisservice.business.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.lisservice.business.dto.CreationLabAnalyzerConfigParam
import vn.vietlife.lisservice.business.dto.LabAnalyzerConfigResult
import vn.vietlife.lisservice.business.dto.UpdateLabAnalyzerConfigParam
import vn.vietlife.lisservice.business.repository.LabAnalyzerConfigProj
import vn.vietlife.lisservice.business.repository.LabAnalyzerConfigRepository
import vn.vietlife.lisservice.business.system.entity.LabAnalyzerConfig
import vn.vietlife.utils.exception.NotFoundException
import java.util.*

@Service
class LabAnalyzerConfigService(
    private val modelMapper: ModelMapper,
    private val labAnalyzerConfigRepository: LabAnalyzerConfigRepository
) {


    fun findById(id: UUID): LabAnalyzerConfig {
        return labAnalyzerConfigRepository.findById(id)
            .orElseThrow { NotFoundException("LabAnalyzerConfig.notFound", "No lab analyzer found for id $id") }
    }

    fun getById(id: UUID): LabAnalyzerConfigResult {
        val entity = findById(id)
        return modelMapper.map(entity, LabAnalyzerConfigResult::class.java)
    }

    fun existByMachineId(machineId: UUID) = labAnalyzerConfigRepository.existsByLabAnalyzerIdAndIsActiveTrueAndIsDeletedFalse(machineId)

    @Transactional
    fun create(param: CreationLabAnalyzerConfigParam): LabAnalyzerConfigResult {
        val entity = modelMapper.map(param, LabAnalyzerConfig::class.java)
        labAnalyzerConfigRepository.save(entity)
        return modelMapper.map(entity, LabAnalyzerConfigResult::class.java)
    }

    @Transactional
    fun update(id: UUID, param: UpdateLabAnalyzerConfigParam): LabAnalyzerConfigResult {
        val entity = findById(id)
        modelMapper.map(param, entity)
        return modelMapper.map(entity, LabAnalyzerConfigResult::class.java)
    }

    fun findAllBySiteId(siteId: UUID, pageable: Pageable): Page<LabAnalyzerConfigProj> {
        return labAnalyzerConfigRepository.findAllBySiteId(siteId, pageable)
    }
}