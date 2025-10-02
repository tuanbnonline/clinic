package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchPricePresRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchPricePresType
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetail
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import vn.vietlife.adminservice.business.category.repository.ServicePriceDetailRepository
import java.util.*

@Service
@Transactional
class PharmaPriceDetailService(
    private val repository: ServicePriceDetailRepository,
    private val objectMapper: ObjectMapper,
    private val servicePriceHistoryService: PharmaPriceHistoryService,
    private val pharmaPriceDetailTempService: PharmaPriceDetailTempService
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
        val rs = servicePriceHistoryService.searchFull(request, pageable).content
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

}
