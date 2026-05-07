package vn.vietlife.customerservice.business.saleline.dto.mapper

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import vn.vietlife.customerservice.business.saleline.dto.projection.ListSaleLineLevelProjection
import vn.vietlife.customerservice.business.saleline.dto.response.ListSaleLineLevelResponse

object SaleLineLevelMapper {

    private fun toListSaleLineResponseDto(p: ListSaleLineLevelProjection): ListSaleLineLevelResponse {
        return ListSaleLineLevelResponse(
            id = p.getId(),
            level = p.getLevel(),
        )
    }

    fun toDtoListSaleLine(list: List<ListSaleLineLevelProjection>?): List<ListSaleLineLevelResponse> =
        list?.map { toListSaleLineResponseDto(it) } ?: emptyList()

    fun toDtoSaleLinePage(page: Page<ListSaleLineLevelProjection>?): Page<ListSaleLineLevelResponse> =
        page?.map { toListSaleLineResponseDto(it) } ?: PageImpl(emptyList())

}