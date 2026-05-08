package vn.vietlife.customerservice.business.saleline.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.customerservice.business.saleline.dto.mapper.SaleLineLevelMapper
import vn.vietlife.customerservice.business.saleline.dto.response.ListSaleLineLevelResponse
import vn.vietlife.customerservice.business.saleline.repository.SaleLineLevelRepository

@Service
@Transactional
class SaleLineLevelService(
    private val saleLineLevelRepository: SaleLineLevelRepository
) {

    fun getSaleLineLevelList(): List<ListSaleLineLevelResponse> {
        return SaleLineLevelMapper.toDtoListSaleLine(saleLineLevelRepository.getSaleLineLevelList())
    }

}