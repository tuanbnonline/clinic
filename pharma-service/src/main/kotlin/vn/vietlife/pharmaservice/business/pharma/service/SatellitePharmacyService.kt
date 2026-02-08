package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.pharmaservice.business.pharma.dto.request.satellitepharmacy.PendingSatellitePharmacySearch
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.PendingSatellitePharmacy
import vn.vietlife.pharmaservice.business.pharma.repository.SatellitePharmacyRepository
import vn.vietlife.utils.RequestUtils

@Service
class SatellitePharmacyService(
    private val satellitePharmacyRepository: SatellitePharmacyRepository,
    private val requestUtils: RequestUtils,
) : StockDocumentService(
    stockDocumentRepository: StockDocumentRepository,
    modelMapper: ModelMapper,
    outpatientClient: OutpatientClient,
    requestUtils: RequestUtils,
    jpaUtils: JpaUtils,
    stockDocumentDetailService: StockDocumentDetailService,
) {

    fun pendingPres(search: PendingSatellitePharmacySearch, pageable: Pageable): Page<PendingSatellitePharmacy> {
        //Co 2 nguon chinh la don thuoc bac si trong khu vuc va don thuoc cua chinh kho y
        return satellitePharmacyRepository.getPendingSatellitePharmacy(search.apply {
            storageId = requestUtils.getStorageId()
            siteId = requestUtils.getSiteId()
            purposeId = purposeId
        }, pageable)
    }

}