package vn.vietlife.adminservice.mobile.business.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.mobile.business.dto.request.SearchSiteRequest
import vn.vietlife.adminservice.mobile.business.dto.response.SearchSiteResponse

@Repository
interface SiteRepositoryCustom {

    fun search(search: SearchSiteRequest, pageable: Pageable): Page<SearchSiteResponse>

}