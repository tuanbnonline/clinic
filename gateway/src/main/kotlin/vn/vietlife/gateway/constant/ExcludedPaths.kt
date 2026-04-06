package vn.vietlife.gateway.constant

object ExcludedPaths {

    const val ADMIN_SERVICE_MOBILE =
        "/admin-service/api/mobile/v1/**"
    const val CUSTOMER_SERVICE_MOBILE =
        "/customer-service/api/mobile/v1/**"

    object MobilePath {
        private const val ADMIN_SERVICE = ADMIN_SERVICE_MOBILE
        private const val CUSTOMER_SERVICE = CUSTOMER_SERVICE_MOBILE

        fun all() = listOf(ADMIN_SERVICE, CUSTOMER_SERVICE)
    }
}