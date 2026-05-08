package vn.vietlife.customerservice.business.saleline.dto.mapper

import vn.vietlife.customerservice.business.saleline.dto.projection.ListSaleLineProjection
import vn.vietlife.customerservice.business.saleline.dto.response.ListSaleLineResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import vn.vietlife.customerservice.business.saleline.dto.projection.ListEmployeeProjection
import vn.vietlife.customerservice.business.saleline.dto.response.ListEmployeeResponse

object SaleLineMapper {

    private fun toListSaleLineResponseDto(p: ListSaleLineProjection): ListSaleLineResponse {
        return ListSaleLineResponse(
            id = p.getId(),
            employeeId = p.getEmployeeId(),
            saleLineType = p.getSaleLineType(),
            saleLineLevel = p.getSaleLineLevel(),
            employeeCode = p.getEmployeeCode(),
            employeeFullName = p.getEmployeeFullName(),
            positionName = p.getPositionName(),
            departmentName = p.getDepartmentName(),
            managerFullName = p.getManagerFullName(),
            activeStatus = p.getActiveStatus()
        )
    }

    fun toDtoListSaleLine(list: List<ListSaleLineProjection>?): List<ListSaleLineResponse> =
        list?.map { toListSaleLineResponseDto(it) } ?: emptyList()

    fun toDtoSaleLinePage(page: Page<ListSaleLineProjection>?): Page<ListSaleLineResponse> =
        page?.map { toListSaleLineResponseDto(it) } ?: PageImpl(emptyList())


    private fun toListEmployeeResponseDto(p: ListEmployeeProjection): ListEmployeeResponse {
        return ListEmployeeResponse(
            id = p.getId(),
            employeeId = p.getEmployeeId(),
            employeeCode = p.getEmployeeCode(),
            employeeFullName = p.getEmployeeFullName(),
            positionName = p.getPositionName(),
            departmentName = p.getDepartmentName(),
        )
    }

    fun toDtoListEmployee(list: List<ListEmployeeProjection>?): List<ListEmployeeResponse> =
        list?.map { toListEmployeeResponseDto(it) } ?: emptyList()

    fun toDtoEmployeePage(
        page: Page<ListEmployeeProjection>?,
        pageable: Pageable
    ): Page<ListEmployeeResponse> {
        return if (pageable.pageSize == Int.MAX_VALUE) {
            val content = page?.map { toListEmployeeResponseDto(it) }?.content ?: emptyList()
            PageImpl(content, Pageable.unpaged(), content.size.toLong())
        } else {
            page?.map { toListEmployeeResponseDto(it) } ?: PageImpl(emptyList(), pageable, 0)
        }
    }

}