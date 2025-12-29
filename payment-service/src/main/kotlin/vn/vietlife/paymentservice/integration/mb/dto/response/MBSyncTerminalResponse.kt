package vn.vietlife.paymentservice.integration.mb.dto.response

data class MBSyncTerminalsResponse(
    val result: List<MBSyncTerminalResponse>,

    )

data class MBSyncTerminalResponse(
    val seq: Long,
    val terminalName: String,
    val terminalId: String,
    val syncStatus: String? = null,
    val syncError: String? = null,
    val message: String? = null,
)

data class MBTerminalsResponse(
    val terminals: List<MBTerminalFeignResponse>,
    val pagination: MBPagination,
)

data class MBTerminalFeignResponse(
    val terminalId: String,
    val merchantId: String,
    val terminalName: String,
    val terminalAddress: String,

    val provinceCode: String,
    val provinceName: String,

    val districtCode: String,
    val districtName: String,

    val wardsCode: String,
    val wardsName: String,

    val mccCode: String,
    val mccName: String,

    val fee: String,

    val bankAccountNumber: String?,
    val bankCode: String?,
    val bankName: String?,
    val bankCurrencyCode: String?,
    val bankAccountName: String?,
    val bankCodeBranch: String?,
    val branchName: String?,

    val status: Int,
)
