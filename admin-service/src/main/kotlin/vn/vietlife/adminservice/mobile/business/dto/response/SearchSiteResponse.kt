package vn.vietlife.adminservice.mobile.business.dto.response

import java.util.UUID
import vn.vietlife.utils.query.*
import java.time.LocalDateTime

data class SearchSiteResponse(

    var id: UUID? = null,

    var code: String? = null,

    var name: String? = null,

    var description: String? = null,

    var isActive: Boolean? = null,

    var orderNum: Int? = null,

    var siteTypeId: UUID? = null,

    var siteTypeName: String? = null,

    var areaId: UUID? = null,

    var areaName: String? = null,

    var fullName: String? = null,

    var documentName: String? = null,

    var fullAdd: String? = null,

    var email: String? = null,

    var faxNumber: String? = null,

    var phoneNumber: String? = null,

    var provinceName: String? = null,

    var createdAt: LocalDateTime? = null

) {
    companion object {
        fun from(t: jakarta.persistence.Tuple): SearchSiteResponse {
            return SearchSiteResponse(
                id = t.getUUID("id"),
                code = t.getString("code"),
                name = t.getString("name"),
                description = t.getString("description"),
                isActive = t.getBoolean("isActive"),
                orderNum = t.getInt("orderNum"),
                siteTypeId = t.getUUID("siteTypeId"),
                siteTypeName = t.getString("siteTypeName"),
                areaId = t.getUUID("areaId"),
                areaName = t.getString("areaName"),
                fullName = t.getString("fullName"),
                documentName = t.getString("documentName"),
                fullAdd = t.getString("fullAdd"),
                email = t.getString("email"),
                faxNumber = t.getString("faxNumber"),
                phoneNumber = t.getString("phoneNumber"),
                provinceName = t.getString("provinceName"),
                createdAt = t.getLocalDateTime("createdAt"),
            )
        }
    }
}
