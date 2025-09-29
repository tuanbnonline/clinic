package vn.vietlife.customerservice.business.promotion.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionRegisterTypeRequest
import vn.vietlife.customerservice.business.promotion.dto.response.RegisterTypesResponse
import vn.vietlife.customerservice.business.promotion.entity.PromotionRegisterType
import vn.vietlife.customerservice.business.promotion.repository.PromotionRegisterTypeRepository
import java.util.*

@Service
@Transactional
class PromotionRegisterTypeService(
    private val promotionRegisterTypeRepository: PromotionRegisterTypeRepository
) {
    fun create(programId: UUID, request: List<PromotionRegisterTypeRequest>): MutableList<PromotionRegisterType> {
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

    fun update(programId: UUID, request: List<PromotionRegisterTypeRequest>) {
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

    fun deleteByProgramId(programId: UUID) {
        promotionRegisterTypeRepository.deleteAllByProgramId(programId)
    }

    fun getByProgramId(programId: UUID): MutableList<RegisterTypesResponse> {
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