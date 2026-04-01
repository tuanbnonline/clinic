package vn.vietlife.adminservice.mobile.business.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.mobile.business.dto.request.SearchSiteRequest
import vn.vietlife.adminservice.mobile.business.dto.response.SearchSiteResponse
import vn.vietlife.adminservice.mobile.business.repository.MobileSiteRepository

@Service
@Transactional
class MobileSiteService(
    private val siteRepository: MobileSiteRepository,
)  {

    fun search(searchSiteRequest: SearchSiteRequest, pageable: Pageable): Page<SearchSiteResponse> {
        return siteRepository.search(searchSiteRequest, pageable)
    }

}