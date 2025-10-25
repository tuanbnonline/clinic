package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchStockPeriodRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.StockPeriodRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.StockPeriodService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import org.springframework.web.bind.annotation.RequestBody
import java.util.UUID

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-periods")
class StockPeriodController(
    private val stockPeriodService: StockPeriodService,
) {

    @GetMapping
    fun getStockPeriods(): BaseResponse {
        return BaseResponse(stockPeriodService.getStockPeriod())
    }

    @GetMapping("/search")
    fun search(searchModel: SearchStockPeriodRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockPeriodService.search(searchModel, pageable))
    }

    @PostMapping
    fun create(@RequestBody stockPeriodRequestDTO: StockPeriodRequestDTO): BaseResponse {
        return BaseResponse(stockPeriodService.create(stockPeriodRequestDTO))
    }

    @PutMapping("/{id}")
    fun update(@RequestBody stockPeriodRequestDTO: StockPeriodRequestDTO, @PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockPeriodService.update(stockPeriodRequestDTO, id))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockPeriodService.delete(id))
    }

    @GetMapping("/{id}")
    fun detail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockPeriodService.findById(id))
    }

    @GetMapping("/last-number-other-value/{year}")
    fun findLastNumberOfOtherValue(@PathVariable year: Int): BaseResponse {
        return BaseResponse(data = stockPeriodService.findLastNumberOfOtherValue(year))
    }

    @GetMapping("/list")
    fun list(): BaseResponse {
        return BaseResponse(stockPeriodService.list())
    }

}