package vn.vietlife.customerservice.business.saleline.dto.mapper

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import vn.vietlife.customerservice.business.saleline.dto.projection.SaleLineLevelProjection
import vn.vietlife.customerservice.business.saleline.dto.response.ListSaleLineLevelResponse

object SaleLineLevelMapper {

    private fun toListSaleLineResponseDto(p: SaleLineLevelProjection): ListSaleLineLevelResponse {
        return ListSaleLineLevelResponse(
            id = p.getId(),
            level = p.getLevel(),
        )
    }

    fun toDtoListSaleLine(list: List<SaleLineLevelProjection>?): List<ListSaleLineLevelResponse> =
        list?.map { toListSaleLineResponseDto(it) } ?: emptyList()

    fun toDtoSaleLinePage(page: Page<SaleLineLevelProjection>?): Page<ListSaleLineLevelResponse> =
        page?.map { toListSaleLineResponseDto(it) } ?: PageImpl(emptyList())

}