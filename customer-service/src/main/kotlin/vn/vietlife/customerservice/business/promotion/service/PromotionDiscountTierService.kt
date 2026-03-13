package vn.vietlife.customerservice.business.promotion.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.customerservice.business.promotion.dto.projection.PromotionDiscountTierProjection
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionDiscountTierItem
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionDiscountTierRequest
import vn.vietlife.customerservice.business.promotion.entity.PromotionDiscountTier
import vn.vietlife.customerservice.business.promotion.exception.PromotionProgramException
import vn.vietlife.customerservice.business.promotion.repository.PromotionDiscountTierRepository
import java.util.*

@Service
class PromotionDiscountTierService(
    private val promotionDiscountTierRepository: PromotionDiscountTierRepository,
) {
    fun getPromotionDiscountTierService(
        search: SearchPromotionDiscountTierRequest,
        pageable: Pageable,
    ): Page<PromotionDiscountTierProjection> {
        return promotionDiscountTierRepository.searchService(search, pageable)
    }

    @Transactional
    fun savePromotionDiscountTierService(
        promotionId: UUID,
        discountTiers: List<PromotionDiscountTierItem>,
    ): List<PromotionDiscountTier> {
        //Validate
        validateDiscountTiersService(discountTiers)

        val entities = mutableListOf<PromotionDiscountTier>()

        val deleteItems = discountTiers.filter { it.isDeleted }
        val items = discountTiers.filter { !it.isDeleted }

        promotionDiscountTierRepository.deleteAllById(deleteItems.map { it.id })

        entities.addAll(items.map {
            PromotionDiscountTier(
                id = it.id,
                promotionId = promotionId,
                discountPercent = it.discountPercent,
                serviceGroupId = it.serviceGroupId,
                toItemIndex = it.toItemIndex,
                fromItemIndex = it.fromItemIndex,
            )
        })
        return promotionDiscountTierRepository.saveAll(entities)
    }

    fun getDiscountByServiceGroupIdAndPromotionIdAndIndex(
        serviceGroupId: UUID,
        promotionId: UUID,
        index: Int,
    ): Double {
        val discountTiers =
            promotionDiscountTierRepository.findAllByPromotionIdAndServiceGroupIdAndFromItemIndexLessThanAndToItemIndexGreaterThan(
                promotionId = promotionId,
                serviceGroupId = serviceGroupId,
                fromItemIndexIsLessThan = index,
                toItemIndexIsGreaterThan = index
            )
        return discountTiers.firstOrNull()?.discountPercent ?: throw PromotionProgramException(
            "notFound",
            "Không tìm thấy chương trình giảm giá"
        )
    }

    fun getPromotionDiscountTierPharma(
        search: SearchPromotionDiscountTierRequest,
        pageable: Pageable,
    ): Page<PromotionDiscountTierProjection> {
        return promotionDiscountTierRepository.searchPharma(search, pageable)
    }

    @Transactional
    fun savePromotionDiscountTierPharma(
        promotionId: UUID,
        discountTiers: List<PromotionDiscountTierItem>,
    ): List<PromotionDiscountTier> {
        //Validate
        validateDiscountTiersPharma(discountTiers)

        val entities = mutableListOf<PromotionDiscountTier>()

        val deleteItems = discountTiers.filter { it.isDeleted }
        val items = discountTiers.filter { !it.isDeleted }

        promotionDiscountTierRepository.deleteAllById(deleteItems.map { it.id })

        entities.addAll(items.map {
            PromotionDiscountTier(
                id = it.id,
                promotionId = promotionId,
                discountPercent = it.discountPercent,
                pharmaGroupId = it.pharmaGroupId,
                toItemIndex = it.toItemIndex,
                fromItemIndex = it.fromItemIndex,
            )
        })
        return promotionDiscountTierRepository.saveAll(entities)
    }

    fun getDiscountByPharmaGroupIdAndPromotionIdAndIndex(
        pharmaGroupId: UUID,
        promotionId: UUID,
        index: Int,
    ): Double {
        val discountTiers =
            promotionDiscountTierRepository.findAllByPromotionIdAndPharmaGroupIdAndFromItemIndexLessThanAndToItemIndexGreaterThan(
                promotionId = promotionId,
                pharmaGroupId = pharmaGroupId,
                fromItemIndexIsLessThan = index,
                toItemIndexIsGreaterThan = index
            )
        return discountTiers.firstOrNull()?.discountPercent ?: throw PromotionProgramException(
            "notFound",
            "Không tìm thấy chương trình giảm giá"
        )
    }

    private fun validateDiscountTiersService(tiers: List<PromotionDiscountTierItem>) {

        val activeTiers = tiers.filter { !it.isDeleted }

        if (activeTiers.isEmpty()) return

        // group theo serviceGroupId
        activeTiers.groupBy { it.serviceGroupId }
            .forEach { (_, groupTiers) ->
                validateGroup(groupTiers)
            }
    }

    private fun validateDiscountTiersPharma(tiers: List<PromotionDiscountTierItem>) {

        val activeTiers = tiers.filter { !it.isDeleted }

        if (activeTiers.isEmpty()) return

        activeTiers.groupBy { it.pharmaGroupId }
            .forEach { (_, groupTiers) ->
                validateGroup(groupTiers)
            }
    }

    private fun validateGroup(tiers: List<PromotionDiscountTierItem>) {

        tiers.forEach {
            if (it.fromItemIndex > it.toItemIndex) {
                throw PromotionProgramException(
                    "notValid",
                    "Từ phải nhỏ hơn hoặc bằng Đến"
                )
            }

            if (it.discountPercent !in 0.0..100.0) {
                throw PromotionProgramException(
                    "notValid",
                    "Phần trăm giảm phải từ 0 đến 100"
                )
            }
        }

        val sorted = tiers.sortedBy { it.fromItemIndex }

        for (i in 0 until sorted.size - 1) {

            val current = sorted[i]
            val next = sorted[i + 1]

            if (current.toItemIndex >= next.fromItemIndex) {
                throw PromotionProgramException(
                    "tierInvalid",
                    "Bậc ${current.fromItemIndex}-${current.toItemIndex} bị chồng lấn với ${next.fromItemIndex}-${next.toItemIndex}"
                )
            }
        }
    }
}