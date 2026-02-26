package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy.SatellitePharmacySearch
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.StockPresDetailItemRequest
import vn.vietlife.pharmaservice.business.pharma.service.SatellitePharmacyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("$ENDPOINT_PREFIX/satellite-pharmacy")
class SatellitePharmacyController(
    private val satellitePharmacyService: SatellitePharmacyService,
) {

    @GetMapping("/pending")
    fun getPending(search: SatellitePharmacySearch, pageable: Pageable) = BaseResponse(
        satellitePharmacyService.pendingPres(search, pageable)
    )

    @PostMapping("/create-by-pres")
    fun createByPres(presCode:String) = BaseResponse(
        satellitePharmacyService.createByPres(presCode)
    )


}