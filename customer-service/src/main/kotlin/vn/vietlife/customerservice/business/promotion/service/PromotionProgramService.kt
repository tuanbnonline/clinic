package vn.vietlife.customerservice.business.promotion.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionProgramRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.dto.response.PromotionProgramProjection
import vn.vietlife.customerservice.business.promotion.entity.PromotionProgram
import vn.vietlife.customerservice.business.promotion.exception.PromotionProgramDuplicateCodeException
import vn.vietlife.customerservice.business.promotion.exception.PromotionProgramNotFoundException
import vn.vietlife.customerservice.business.promotion.repository.PromotionProgramRepository

@Service
class PromotionProgramService(
    private val promotionProgramRepository: PromotionProgramRepository,
    private val modelMapper: ModelMapper
) {
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramDTO> {
        return promotionProgramRepository.search(search, pageable)
    }

    fun searchAllDetail(search: SearchPromotionProgramDTO, pageable: Pageable): Page<PromotionProgramProjection> {
        return promotionProgramRepository.searchDetail(search, pageable)
    }

    fun getById(id: Long): PromotionProgram {
        return promotionProgramRepository.findFirstByIdAndIsActiveTrueAndIsDeletedFalse(id)
            ?: throw PromotionProgramNotFoundException("notFound", "PromotionProgram not found")
    }

    fun create(request: PromotionProgramRequestDTO): PromotionProgram {
        if (promotionProgramRepository.findAllByCodeAndIsDeleted(request.code).isNotEmpty()) {
            throw PromotionProgramDuplicateCodeException("duplicateCode", "Duplicate code")
        }
        val entity = modelMapper.map(request, PromotionProgram::class.java)
        return promotionProgramRepository.save(entity)
    }

    fun update(id: Long, request: PromotionProgramRequestDTO): PromotionProgram {
        getById(id)
        val sameCodeEntities = promotionProgramRepository.findAllByCodeAndIsDeleted(request.code)
        if (sameCodeEntities.find { it.id != id } != null) {
            throw PromotionProgramDuplicateCodeException("duplicateCode", "Duplicate code")
        }

        val entity = modelMapper.map(request, PromotionProgram::class.java).apply {
            this.id = id
        }
        return promotionProgramRepository.save(entity)
    }

    fun delete(id: Long) {
        getById(id).apply {
            this.isDeleted = true
            promotionProgramRepository.save(this)
        }
    }
}