package vn.vietlife.customerservice.business.pricePolicy.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.pricePolicy.dto.request.PricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.response.PricePolicyDetailProjection
import vn.vietlife.customerservice.business.pricePolicy.entity.PricePolicyDetail
import vn.vietlife.customerservice.business.pricePolicy.repository.PricePolicyDetailRepository
import java.util.*

@Service
@Transactional
class PricePolicyDetailService(
    private val pricePolicyDetailRepository: PricePolicyDetailRepository,
    private val modelMapper: ModelMapper
) {
    fun createPricePolicyDetail(request: PricePolicyDetailRequest): PricePolicyDetail {
        return pricePolicyDetailRepository.save(modelMapper.map(request, PricePolicyDetail::class.java))
    }

    fun deletePricePolicyDetail(id: UUID) {
        return pricePolicyDetailRepository.deleteById(id)
    }

    fun search(search: SearchPricePolicyDetailRequest, pageable: Pageable): Page<PricePolicyDetailProjection> {
        return pricePolicyDetailRepository.search(search, pageable)
    }
}