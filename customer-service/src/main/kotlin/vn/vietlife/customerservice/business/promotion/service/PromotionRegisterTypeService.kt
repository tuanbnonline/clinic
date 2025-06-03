package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionRegisterTypeRequest
import vn.vietlife.customerservice.business.promotion.dto.response.RegisterTypesResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionRegisterType
import vn.vietlife.customerservice.business.promotion.repository.PromotionRegisterTypeRepository

@Service
@Transactional
class PromotionRegisterTypeService(
    private val promotionRegisterTypeRepository: PromotionRegisterTypeRepository
) {
    fun create(programId: Long, request: List<PromotionRegisterTypeRequest>): MutableList<PromotionRegisterType> {
        return request.map {
            PromotionRegisterType(
                programId = programId,
                registerType = it.registerType,
                priceType = it.priceType,
            )
        }.run {
            promotionRegisterTypeRepository.saveAll(this)
        }
    }

    fun update(programId: Long, request: List<PromotionRegisterTypeRequest>) {
        deleteByProgramId(programId)
        return request.map {
            PromotionRegisterType(
                programId = programId,
                registerType = it.registerType,
                priceType = it.priceType,
            )
        }.run {
            promotionRegisterTypeRepository.saveAll(this)
        }
    }

    fun deleteByProgramId(programId: Long) {
        promotionRegisterTypeRepository.deleteAllByProgramId(programId)
    }

    fun getByProgramId(programId: Long): MutableList<RegisterTypesResponse> {
        return promotionRegisterTypeRepository.findByProgramId(programId)
            .mapTo(mutableListOf()) {
                RegisterTypesResponse(
                    registerType = it.getRegisterTypeId(),
                    registerTypeName = it.getRegisterTypeName(),
                    priceTypeName = it.getPriceTypeName(),
                    priceType = it.getPriceTypeId(),
                )
            }
    }
}