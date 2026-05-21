package vn.vietlife.adminservice.business.category.dto.import

import com.alibaba.excel.annotation.ExcelProperty
import java.math.BigDecimal
import java.time.LocalDate

data class StoragePeriodBeginningDTO(
    @ExcelProperty("STT")
    var index: Int? = null,

    @ExcelProperty("Mã dược")
    var pharmaCode: String? = null,

    @ExcelProperty("Tên dược")
    var pharmaName: String? = null,

    @ExcelProperty("Đơn vị tính")
    var unitName: String? = null,

    @ExcelProperty("Mã đơn vị tính")
    var unitCode: String? = null,

    @ExcelProperty("Số lô")
    var batchNumber: String? = null,

    @ExcelProperty("Mã phiếu nhập")
    var docCode: String? = null,

    @ExcelProperty("Hạn sử dụng")
    var expireDate: LocalDate? = null,

    @ExcelProperty("Đơn giá nhập")
    var pricePurchase: BigDecimal? = null,

    @ExcelProperty("Đơn giá vốn")
    var priceCost: BigDecimal? = null,

    @ExcelProperty("Đơn giá bán")
    var priceSell: BigDecimal? = null,

    @ExcelProperty("Số lượng")
    var quantity: BigDecimal? = null,

    @ExcelProperty("Thành tiền giá nhập")
    var totalPricePurchase: BigDecimal? = null,

    @ExcelProperty("Thành tiền giá vốn")
    var totalPriceCost: BigDecimal? = null,

    @ExcelProperty("Thành tiền giá bán")
    var totalPriceSell: BigDecimal? = null,
) {

    fun updateTotals() {
        totalPricePurchase = if (quantity != null && pricePurchase != null) quantity!! * pricePurchase!! else null
        totalPriceCost = if (quantity != null && priceCost != null) quantity!! * priceCost!! else null
        totalPriceSell = if (quantity != null && priceSell != null) quantity!! * priceSell!! else null
    }
}
