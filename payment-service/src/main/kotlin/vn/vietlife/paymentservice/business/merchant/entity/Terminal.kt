package vn.vietlife.paymentservice.business.merchant.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.payment.MBBankConstant
import vn.vietlife.paymentservice.integration.mb.dto.request.MBSyncTerminalNonOTPFeignRequest
import java.util.*

@Entity
@Table(schema = "hms", name = "terminal")
class Terminal(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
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
) {
    constructor(mbBank: MBSyncTerminalNonOTPFeignRequest) : this(
        terminalId = mbBank.terminalId,
        terminalName = mbBank.terminalName,
        terminalAddress = mbBank.terminalAddress,
        provinceCode = mbBank.provinceCode,
        districtCode = mbBank.districtCode,
        wardsCode = mbBank.wardsCode,
        mccCode = mbBank.mccCode,
        fee = mbBank.fee,
        bankCode = mbBank.bankCode,
        bankCodeBranch = mbBank.bankCodeBranch,
        bankAccountNumber = mbBank.bankAccountNumber,
        bankAccountName = mbBank.bankAccountName,
        bankCurrencyCode = mbBank.bankCurrencyCode,
        status = mbBank.status,
    )

}