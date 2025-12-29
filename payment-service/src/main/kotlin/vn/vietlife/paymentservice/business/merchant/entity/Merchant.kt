package vn.vietlife.paymentservice.business.merchant.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "merchant")
class Merchant(
    @Id
    val id: UUID? = null,
    val merchantName: String? = null,
    val shortMerchantName: String? = null,
    val username: String? = null,
    val merchantAddress: String? = null,
    val merchantIdentity: String? = null,

    val provinceCode: String? = null,
    val provinceName: String? = null,
    val districtCode: String? = null,
    val districtName: String? = null,
    val wardsCode: String? = null,
    val wardsName: String? = null,

    val paymentType: Int? = null,

    val contactName: String? = null,
    val contactEmail: String? = null,
    val contactPhone: String? = null,

    val bankCode: String? = null,
    val bankName: String? = null,
    val bankBranchCode: String? = null,
    val bankBranchName: String? = null,

    val bankCurrencyCode: String? = null,
    val bankCurrencyName: String? = null,

    val bankAccountName: String? = null,
    val bankAccountNumber: String? = null,

    val status: Int? = null,
    val fee: BigDecimal? = null,

    val createBy: String? = null,
    val typeQr: String? = null,
) {
}