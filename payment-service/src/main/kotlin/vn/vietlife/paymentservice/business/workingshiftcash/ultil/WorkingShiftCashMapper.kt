package vn.vietlife.paymentservice.business.workingshiftcash.ultil

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.DetailCloseWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.DetailWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.SearchWorkingShiftCashResponseDTO
import vn.vietlife.paymentservice.business.workingshiftcash.dto.response.WorkingShiftCashProjection

object WorkingShiftCashMapper {

    private fun mapToDTOSearch(
        projection: WorkingShiftCashProjection,
    ): SearchWorkingShiftCashResponseDTO {

        return SearchWorkingShiftCashResponseDTO(
            id = projection.getId(),
            status = projection.getStatus(),
            shiftCode = projection.getShiftCode(),
            openedAt = projection.getOpenedAt(),
            openedBy = projection.getOpenedBy(),
            closedAt = projection.getClosedAt(),
            closedBy = projection.getClosedBy(),
            openingCash = projection.getOpeningCash(),
            expectedCash = projection.getExpectedCash(),
            withdrawnCash = projection.getWithdrawnCash(),
            remainingCash = projection.getRemainingCash()
        )
    }

    fun mapToDTODetail(
        projection: WorkingShiftCashProjection,
    ): DetailWorkingShiftCashResponseDTO {

        return DetailWorkingShiftCashResponseDTO(
            id = projection.getId(),
            status = projection.getStatus(),
            shiftCode = projection.getShiftCode(),
            openedAt = projection.getOpenedAt(),
            openedBy = projection.getOpenedBy(),
            closedAt = projection.getClosedAt(),
            closedBy = projection.getClosedBy(),
            openingCash = projection.getOpeningCash(),
            expectedCash = projection.getExpectedCash(),
            withdrawnCash = projection.getWithdrawnCash(),
            remainingCash = projection.getRemainingCash(),
            officialCash = projection.getOfficialCash(),
            actualCash = projection.getActualCash(),
            difference = projection.getDifference()
        )
    }

    fun mapToDTOList(
        list: List<WorkingShiftCashProjection>
    ): List<SearchWorkingShiftCashResponseDTO> {

        return list.map { item ->
            mapToDTOSearch(item)
        }
    }

    fun mapToPageDTO(
        page: Page<WorkingShiftCashProjection>,
        pageable: Pageable
    ): Page<SearchWorkingShiftCashResponseDTO> {

        val dtoList = page.content.map { item ->
            mapToDTOSearch(item)
        }

        return PageImpl(dtoList, pageable, page.totalElements)
    }

    fun mapToDetailCloseWorkingShiftCashResponseDTO(
        projection: WorkingShiftCashProjection,
    ): DetailCloseWorkingShiftCashResponseDTO {

        return DetailCloseWorkingShiftCashResponseDTO(
            id = projection.getId(),
            shiftCode = projection.getShiftCode(),
            openedAt = projection.getOpenedAt(), //Thời gian mở ca
            closedBy = projection.getClosedBy(), //Người đóng ca
            expectedCash = projection.getExpectedCash(), //Tiền sổ sách cuối ca
        )
    }
}