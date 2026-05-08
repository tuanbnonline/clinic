package vn.vietlife.adminservice.business.category.dto.mapper

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import vn.vietlife.adminservice.business.category.dto.response.SearchEmployeeProjection
import vn.vietlife.adminservice.business.category.dto.response.SearchListEmployeeSaleLineResponse

object EmployeeSaleLineMapper {

    private fun toListSaleLineResponseDto(p: SearchEmployeeProjection): SearchListEmployeeSaleLineResponse {
        return SearchListEmployeeSaleLineResponse(
            id = p.getId(),
            employeeCode = p.getCode(),
            employeeFullName = p.getFullName(),
            positionName = p.getPositionName(),
            departmentName = p.getDepartmentName(),
        )
    }

    fun toDtoListSaleLine(list: List<SearchEmployeeProjection>?): List<SearchListEmployeeSaleLineResponse> =
        list?.map { toListSaleLineResponseDto(it) } ?: emptyList()

    fun toDtoSaleLinePage(
        page: Page<SearchEmployeeProjection>?,
        pageable: Pageable
    ): Page<SearchListEmployeeSaleLineResponse> {
        return if (pageable.pageSize == Int.MAX_VALUE) {
            val content = page?.map { toListSaleLineResponseDto(it) }?.content ?: emptyList()
            PageImpl(content, Pageable.unpaged(), content.size.toLong())
        } else {
            page?.map { toListSaleLineResponseDto(it) } ?: PageImpl(emptyList(), pageable, 0)
        }
    }

}