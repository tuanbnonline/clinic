//package vn.vld.business.system.lab_analyzer_config
//
//import org.springframework.data.domain.Pageable
//import org.springframework.stereotype.Service
//import org.springframework.transaction.annotation.Transactional
//import vn.rananu.spring.mvc.exception.NotFoundException
//import vn.rananu.spring.mvc.mapper.ModelMapper
//import vn.vld.entity.system.LabAnalyzerConfig
//
//@Service
//class LabAnalyzerConfigService(
//    private val labAnalyzerConfigRepository: LabAnalyzerConfigRepository
//) {
//    companion object {
//        val modelMapper = ModelMapper.INSTANCE
//    }
//
//    fun findById(id: UUID): LabAnalyzerConfig {
//        return labAnalyzerConfigRepository.findById(id)
//            .orElseThrow { NotFoundException("No lab analyzer found for id $id") }
//    }
//
//    fun getById(id: UUID): LabAnalyzerConfigResult {
//        val entity = findById(id)
//        return modelMapper.toDTO(entity, LabAnalyzerConfigResult::class.java)
//    }
//
//    @Transactional
//    fun create(param: CreationLabAnalyzerConfigParam): LabAnalyzerConfigResult {
//        val entity = modelMapper.toEntity(param, LabAnalyzerConfig::class.java)
//        labAnalyzerConfigRepository.save(entity)
//        return modelMapper.toDTO(entity, LabAnalyzerConfigResult::class.java)
//    }
//
//    @Transactional
//    fun update(id: UUID, param: UpdateLabAnalyzerConfigParam): LabAnalyzerConfigResult {
//        val entity = findById(id)
//        modelMapper.transferFields(param, entity, true)
//        return modelMapper.toDTO(entity, LabAnalyzerConfigResult::class.java)
//    }
//
//    fun findAllBySiteId(siteId: UUID, pageable: Pageable): List<LabAnalyzerConfigProj> {
//        return labAnalyzerConfigRepository.findAllBySiteId(siteId, pageable)
//    }
//}