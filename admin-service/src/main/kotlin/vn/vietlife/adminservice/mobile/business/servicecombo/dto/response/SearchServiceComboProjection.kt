package vn.vietlife.adminservice.mobile.business.servicecombo.dto.response

import java.util.UUID

interface SearchServiceComboProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getName(): String?
}