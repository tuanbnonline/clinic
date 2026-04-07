package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.AdminClient
import vn.vietlife.utils.feign.dto.response.admin.StorageFeignResponse

@Component
class StorageHelper(
    private val adminClient: AdminClient,
    private val requestUtils: RequestUtils,
) {
    fun getStorageUserSite(): List<StorageFeignResponse> {
        val storages = adminClient.getStoragesBySiteUser(
            requestUtils.getSiteId()!!,
            requestUtils.getUserId()!!,
        )
            .takeIf { it.status == HttpStatus.OK.value() }
            ?.data ?: emptyList()

        return storages
    }

    fun getStorageIds() = getStorageUserSite().mapNotNull { it.id }
}