package vn.vietlife.paymentservice.integration.mb.dto.request

import vn.vietlife.core.constant.payment.MBBankConstant

data class MBSyncTerminalNonOTPFeignRequest(
    var terminalId: String? = null,
    var terminalName: String? = null,
    var terminalAddress: String? = null,
    var provinceCode: String? = MBBankConstant.provinceCode,
    var districtCode: String? = MBBankConstant.districtCode,
    var wardsCode: String? = MBBankConstant.wardsCode,
    var mccCode: String? = MBBankConstant.mccCode,
    var fee: String? = null,
    var bankCode: String? = MBBankConstant.bankCode,
    var bankCodeBranch: String? = MBBankConstant.bankBranchCode,
    var bankAccountNumber: String? = null,
    var bankAccountName: String? = null,
    var bankCurrencyCode: String? = MBBankConstant.bankCurrencyCode,
    var status: Number? = null,
)

data class MBSyncTerminalsNonOTPFeignRequest(
    val terminals: List<MBSyncTerminalNonOTPFeignRequest>,
)