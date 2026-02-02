package vn.vietlife.customerservice.business.pricePolicy.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.pricePolicy.dto.request.PricePolicyGeneralRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.response.PricePolicyProjection
import vn.vietlife.customerservice.business.pricePolicy.entity.PricePolicy
import vn.vietlife.customerservice.business.pricePolicy.exception.PricePolicyNotFoundException
import vn.vietlife.customerservice.business.pricePolicy.repository.PricePolicyRepository
import java.time.LocalDate
import java.util.*

@Service
@Transactional
class PricePolicyService(
    private val pricePolicyRepository: PricePolicyRepository,
    private val modelMapper: ModelMapper,
) {
    fun getPricePolicyByIdDetail(id: UUID) {

    }

    fun getById(id: UUID): PricePolicy {
        return pricePolicyRepository.findByIdAndIsDeleted(id)
            ?: throw PricePolicyNotFoundException("notFound", "Không tìm thấy chính sách giá")
    }

    fun createPricePolicy(request: PricePolicyGeneralRequest): PricePolicy {
        return pricePolicyRepository.save(modelMapper.map(request, PricePolicy::class.java))
    }

    fun updatePricePolicy(id: UUID, request: PricePolicyGeneralRequest): PricePolicy {
        val oldEntity = getById(id)
        val newEntity = modelMapper.map(request, PricePolicy::class.java)
        if (oldEntity.isActive == true && newEntity.isActive == false) {
            newEntity.expireDate = LocalDate.now()
        }
        return pricePolicyRepository.save(newEntity)
    }

    fun deletePricePolicy(id: UUID): PricePolicy {
        return getById(id).apply {
            isDeleted = true
            pricePolicyRepository.save(this)
        }
    }

    fun search(search: SearchPricePolicyRequest, pageable: Pageable): Page<PricePolicyProjection> {
        return pricePolicyRepository.search(search, pageable)
    }
}