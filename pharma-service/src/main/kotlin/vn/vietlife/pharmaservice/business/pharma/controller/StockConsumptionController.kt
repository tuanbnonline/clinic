package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.service.StockConsumptionService


@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-consumption")
class StockConsumptionController(
    private val stockConsumptionService: StockConsumptionService,
) {


}