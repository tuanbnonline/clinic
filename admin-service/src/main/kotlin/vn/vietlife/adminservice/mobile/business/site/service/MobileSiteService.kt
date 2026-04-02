package vn.vietlife.adminservice.mobile.business.site.service

import jakarta.transaction.Transactional
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.mobile.business.site.repository.MobileSiteRepository
import vn.vietlife.adminservice.mobile.business.site.dto.response.SearchSiteResponse

@Service
@Transactional
class MobileSiteService(
    private val siteRepository: MobileSiteRepository,
)  {

    fun search(pageable: Pageable): Page<SearchSiteResponse> {
        return siteRepository.search(pageable)
            .map { SearchSiteResponse.from(it) }
    }

}