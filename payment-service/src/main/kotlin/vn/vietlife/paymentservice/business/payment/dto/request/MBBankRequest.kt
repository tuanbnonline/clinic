package vn.vietlife.paymentservice.business.payment.dto.request

import org.checkerframework.checker.units.qual.N
import vn.vietlife.core.constant.payment.MBBankConstant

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

data class SyncTerminalNonOTPRequest(
    val terminalId: String? = null,
    val terminalName: String? = null,
    val terminalAddress: String? = null,
    val provinceCode: String? = MBBankConstant.provinceCode,
    val districtCode: String? = MBBankConstant.districtCode,
    val wardsCode: String? = MBBankConstant.wardsCode,
    val mccCode: String? = MBBankConstant.mccCode,
    val fee: String? = null,
    val bankCode: String? = MBBankConstant.bankCode,
    val bankCodebranch: String? = MBBankConstant.bankBranchCode,
    val bankAcountNumber: String? = null,
    val bankAcountName: String? = null,
    val bankCurrencyCode: String? = MBBankConstant.bankCurrencyCode,
    val status: Number? = null,
) {}

data class QrCodeRequest(
    val terminalId: String? = null,
    val qrcodeType: Number? = null,
    val partnerType: String? = null,
    val initMethod: Number? = null,
    val transactionAmount: Number? = null,
    val billNumber: String? = null,
    val additionalAddress: Number? = 0,
    val additionalMobile: Number? = 0,
    val additionalEmail: Number? = 0,
    val referenceLabelTime: String? = null, //định dạng yymmddhhmm
    val referenceLabelCode: String? = null,
    val transactionPurpose: String? = null,
    val activeDuration: Number? = 5,
    val addInfo: List<AdditionalData>? = null,
    val customerName: String? = null,
    val customerID: String? = null,
    val addInfoExtend: String? = null,
    val isUpdate: Number? = null, // 0-tạo mới, 1-update
) {}

