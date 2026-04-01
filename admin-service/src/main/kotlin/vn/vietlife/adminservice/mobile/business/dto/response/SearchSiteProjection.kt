package vn.vietlife.adminservice.mobile.business.dto.response

import java.util.UUID

interface SearchSiteProjection {

    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
    fun getFullName(): String?
}