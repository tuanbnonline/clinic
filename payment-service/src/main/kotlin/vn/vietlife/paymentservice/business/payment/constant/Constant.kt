package vn.vietlife.paymentservice.business.payment.constant

const val API_PREFIX = "/api"
const val API_VERSION = "/v1"
const val ENDPOINT_PREFIX = API_PREFIX + API_VERSION

enum class FeeStatus {
    UNPAID,
    PAID
}

const val VOUCHER = "VOUCHER"
const val MEMBERCARD = "MEMBERCARD"

const val HU = "HU"
const val HPDV = "TR01"
const val HPMG = "T03"