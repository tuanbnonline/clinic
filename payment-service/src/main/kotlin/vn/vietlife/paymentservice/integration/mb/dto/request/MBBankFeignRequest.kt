package vn.vietlife.paymentservice.integration.mb.dto.request


data class MBBankMerchantOrderUpdateRequest(
    val traceTransfer: String? = null,
    val storeLabel: String? = null,
    val terminalLabel: String? = null,
    val debitAmount: String? = null,
    val realAmount: String? = null,
    val payDate: String? = null,
    val respCode: String? = null,
    val respDesc: String? = null,
    val checkSum: String? = null,
    val rate: String? = null,
    val billNumber: String? = null,
    val consumerLabelTerm: String? = null,
    val referenceLabelCode: String? = null,
    val referenceLabel: List<String>? = null,
    val userName: String? = null,
    val ftCode: String? = null,
    val endPointUrl: String? = null,
    val additionalData: List<AdditionalData>? = null,
    val customerAccount: String? = null,
    val customerName: String? = null,
    val bankCode: String? = null,
    val paymentDetail: String? = null,
    val partnerType: String? = null,
    val processingDate: String? = null,
) {}

data class AdditionalData(
    val key: String? = null,
    val value: String? = null,
) {}

