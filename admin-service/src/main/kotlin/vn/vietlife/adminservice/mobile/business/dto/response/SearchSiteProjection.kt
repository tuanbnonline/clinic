package vn.vietlife.adminservice.mobile.business.dto.response

import java.util.UUID

interface SearchSiteProjection {

    fun getId(): UUID?

    fun getCode(): String?

    fun getName(): String?

    fun getDescription(): String?

    fun getIsActive(): Boolean?

    fun getOrderNum(): Int?

    fun getSiteTypeId(): UUID?

    fun getSiteTypeName(): String?

    fun getAreaId(): UUID?

    fun getAreaName(): String?

    fun getFullName(): String?

    fun getDocumentName(): String?

    fun getFullAdd(): String?

    fun getEmail(): String?

    fun getFaxNumber(): String?

    fun getPhoneNumber(): String?

    fun getProvinceName(): String?
}