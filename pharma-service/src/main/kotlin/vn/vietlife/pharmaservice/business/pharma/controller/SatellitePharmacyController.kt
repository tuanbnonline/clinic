package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy.PendingSatellitePharmacySearch
import vn.vietlife.pharmaservice.business.pharma.service.SatellitePharmacyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/satellite-pharmacy")
class SatellitePharmacyController(
    private val satellitePharmacyService: SatellitePharmacyService,
) {

    @GetMapping("/pending")
    fun getPending(search: PendingSatellitePharmacySearch, pageable: Pageable) = BaseResponse(
        satellitePharmacyService.pendingPres(search, pageable)
    )

}