package vn.vietlife.adminservice.mobile.business.site.dto.response

import java.util.UUID

interface SearchSiteProjection {

    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getFullName(): String?
}