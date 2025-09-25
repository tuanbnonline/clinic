package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.*
import vn.vietlife.adminservice.business.category.dto.response.PharmaPriceDetailTempFullProjection
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetail
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import vn.vietlife.adminservice.business.category.exception.ServicePriceNotFoundException
import vn.vietlife.adminservice.business.category.repository.PharmaPriceRepository
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import java.util.*

@Service
@Transactional
class PharmaPriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val objectMapper: ObjectMapper,
    private val pharmaPriceHistoryService: PharmaPriceHistoryService,
    private val pharmaPriceDetailTempService: PharmaPriceDetailTempService,
    private val pharmaPriceRepository: PharmaPriceRepository,
) {

    //Search o bang tam
    fun search(
        dto: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable = Pageable.unpaged()
    ): Map<UUID?, Map<UUID?, List<Double?>>> {
        //Lay gia hien tai o bang detail, lay gia moi o bang detail temp
        val rs = pharmaPriceDetailTempService.searchFull(dto, pageable).content
        return rs.groupBy { it.pharmaId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: 0.0, it.newPrice ?: 0.0) }
            }
    }

    //Truong hop xem lai bang gia da phe duyet
    //Tra ve matrix[serviceId][priceTypeId] = price
    //Lay tu bang servicePriceHistory
    fun viewHistory(
        request: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable
    ): Map<UUID?, Map<UUID?, List<Double>?>> {
        val rs = pharmaPriceHistoryService.searchFull(request, pageable).content
        return rs.groupBy { it.pharmaId }
            .mapValues { (_, list) ->
                list.associate { it.typePriceId to listOf(it.price ?: 0.0) }
            }
    }

    //Chi luu vao bang tam
    fun save(dto: PharmaPriceDetailRequestDTO): MutableList<PharmaPriceDetailTemp> {
        return pharmaPriceDetailTempService.save(dto)
    }

    fun searchPricePres(search: SearchPricePresRequestDTO): List<PharmaPriceDetail> {
        if (search.type == SearchPricePresType.RETAIL) {
            return repository.searchPricePresRetail(search)
        }
        return emptyList()
    }


    fun saveV2(dto: PharmaPriceDetailRequestV2): List<PharmaPriceDetailTemp>? {
        return pharmaPriceDetailTempService.saveV2(dto)
    }

    fun searchV2(
        request: SearchPharmaPriceDetailRequestDTO,
        pageable: Pageable,
    ): Page<PharmaPriceDetailTempFullProjection> {
        return pharmaPriceDetailTempService.searchFullV2(request, pageable)
    }

    fun searchHistoryV2(request: SearchPharmaPriceDetailRequestDTO, pageable: Pageable): Page<*> {
        val csp = pharmaPriceRepository.findById(request.cspId)
            .orElseThrow { ServicePriceNotFoundException("notFound", "Service price not found") }
        return if (csp.isActive || csp.version != null) {
            //TH đã áp dụng và đang áp dụng
            pharmaPriceHistoryService.searchFullV2(request, pageable)
        } else {
            //TH chưa áp dụng
            searchV2(request, pageable)
        }
    }
}
