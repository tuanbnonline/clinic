package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.pharmaservice.business.pharma.repository.StockCouncilRepository
import java.util.*

@Service
class StockCouncilService(
    private val stockCouncilRepository: StockCouncilRepository,
) {
    fun saveAllCouncils(stockCouncils: List<StockCouncil>): MutableList<StockCouncil> {
        return stockCouncilRepository.saveAll(stockCouncils)
    }

    fun saveAllCouncilsWithPsdId(psdId: UUID, stockCouncils: List<StockCouncil>): MutableList<StockCouncil> {
        stockCouncilRepository.deleteAllByPsdId(psdId)
        return stockCouncilRepository.saveAll(stockCouncils.map {
            it.id = null
            it
        })
    }

    fun getAllByPsdId(psdId: UUID): List<StockCouncil> {
        return stockCouncilRepository.findAllByPsdId(psdId)
    }

}