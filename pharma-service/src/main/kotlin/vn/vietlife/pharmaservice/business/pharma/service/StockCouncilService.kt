package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.repository.StockCouncilRepository

@Service
class StockCouncilService(
    private val stockCouncilRepository: StockCouncilRepository
) {
    fun saveAllCouncils(stockCouncils: List<StockCouncil>): MutableList<StockCouncil> {
        return stockCouncilRepository.saveAll(stockCouncils)
    }

    fun saveAllCouncilsWithPsdId(psdId: Long, stockCouncils: List<StockCouncil>): MutableList<StockCouncil> {
        stockCouncilRepository.deleteAllByPsdId(psdId)
        return stockCouncilRepository.saveAll(stockCouncils)
    }

    fun getAllByPsdId(psdId: Long): List<StockCouncil> {
        return stockCouncilRepository.findAllByPsdId(psdId)
    }

}