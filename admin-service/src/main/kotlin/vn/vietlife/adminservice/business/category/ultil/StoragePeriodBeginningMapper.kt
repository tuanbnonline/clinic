package vn.vietlife.adminservice.business.category.ultil

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import vn.vietlife.adminservice.business.category.dto.import.StoragePeriodBeginningDTO
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningProjection
import vn.vietlife.adminservice.business.category.dto.response.StoragePeriodBeginningProjectionImpl
import java.math.BigDecimal

object StoragePeriodBeginningMapper {

    private fun mapToDTO(
        projection: StoragePeriodBeginningProjection,
        index: Int
    ): StoragePeriodBeginningDTO {
        return StoragePeriodBeginningDTO(
            index = index,
            pharmaCode = projection.getPharmaCode(),
            pharmaName = projection.getPharmaName(),
            unitName = projection.getUnitName(),
            unitCode = projection.getUnitCode(),
            batchNumber = projection.getBatchNumber(),
            docCode = projection.getPharmaStockDocumentCode(),
            expireDate = projection.getExpireDate(),
            pricePurchase = projection.getPricePurchase(),
            priceCost = projection.getPriceCost(),
            priceSell = projection.getPriceSell(),
            quantity = projection.getQuantity()?.let { BigDecimal(it.toString()) }
        ).apply {
            updateTotals()
        }
    }

    fun mapToDTOList(list: List<StoragePeriodBeginningProjection>): List<StoragePeriodBeginningDTO> {
        return list.mapIndexed { idx, item ->
            mapToDTO(item, idx + 1)
        }
    }

    private fun mapDTOToProjection(dto: StoragePeriodBeginningDTO): StoragePeriodBeginningProjection {
        return StoragePeriodBeginningProjectionImpl(
            storageId = null,
            pharmaId = null,
            pharmaCode = dto.pharmaCode,
            pharmaName = dto.pharmaName,
            unitId = null,
            unitCode = dto.unitCode,
            unitName = dto.unitName,
            batchNumber = dto.batchNumber,
            docRef = null,
            expireDate = dto.expireDate,
            docDate = null,
            pharmaStockDocumentCode = dto.docCode,
            pricePurchase = dto.pricePurchase,
            priceCost = dto.priceCost,
            priceSell = dto.priceSell,
            quantity = dto.quantity?.toDouble()
        )
    }

    fun mapDTOListToProjectionList(list: List<StoragePeriodBeginningDTO>): List<StoragePeriodBeginningProjection> {
        return list.map { mapDTOToProjection(it) }
    }

    fun mapDTOListToProjectionPagingList(
        list: List<StoragePeriodBeginningDTO>,
        pageable: Pageable
    ): Page<StoragePeriodBeginningProjection> {

        val projectionList = list.map { mapDTOToProjection(it) }

        val effectivePageable = if (pageable.isUnpaged) {
            PageRequest.of(0, projectionList.size.coerceAtLeast(1))
        } else {
            pageable
        }

        val start = effectivePageable.offset.toInt()
        val end = (start + effectivePageable.pageSize).coerceAtMost(projectionList.size)

        val pageContent = if (start < end) projectionList.subList(start, end) else emptyList()

        return PageImpl(pageContent, effectivePageable, projectionList.size.toLong())
    }

}