package vn.vietlife.customerservice.business.serviceCustomerCombo.dto.response

import vn.vietlife.customerservice.constant.CustomerPaymentStatus
import vn.vietlife.customerservice.constant.ServiceCustomerComboStatus
import vn.vietlife.utils.mapper.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class ExportServiceCustomerComboDTO(

    var index: Int? = 0,

    @ExcelColumn("id")
    var id: UUID? = null,

    @ExcelColumn("customerCode")
    var customerCode: String? = null,

    @ExcelColumn("customerName")
    var customerName: String? = null,

    @ExcelColumn("customerGender")
    var customerGender: String? = null,

    @ExcelColumn("customerYearOfBirth")
    var customerYearOfBirth: Int? = null,

    @ExcelColumn("customerFullAdd")
    var customerFullAdd: String? = null,

    @ExcelColumn("comboName")
    var comboName: String? = null,

    @ExcelColumn("comboCode")
    var comboCode: String? = null,

    @ExcelColumn("priceSell")
    var priceSell: BigDecimal? = null,

    @ExcelColumn("priceSell")
    @FormatNumber
    var priceSellString: String? = null,

    @ExcelColumn("employeeName")
    var employeeName: String? = null,

    @ExcelColumn("contractTime")
    var contractTime: LocalDateTime? = null,

    @ExcelColumn("activeTime")
    var activeTime: LocalDateTime? = null,

    @ExcelColumn("expiredTime")
    var expiredTime: LocalDateTime? = null,

    @ExcelColumn("contractTime")
    @FormatDate
    var contractTimeString: String? = null,

    @ExcelColumn("activeTime")
    @FormatDate
    var activeTimeString: String? = null,

    @ExcelColumn("expiredTime")
    @FormatDate
    var expiredTimeString: String? = null,

    @ExcelColumn("isActive")
    var isActive: Boolean? = null,

    @ExcelColumn("isActive")
    @BooleanLabel(
        trueLabel = "Có hiệu lực",
        falseLabel = "Không hiệu lực",
        nullLabel = "Có hiệu lực"
    )
    var activeStatus: String? = null,

    @ExcelColumn("paymentStatus")
    @EnumLabel(enumClass = CustomerPaymentStatus::class, auto = true)
    var paymentStatus: String? = null,

    @ExcelColumn("status")
    @EnumLabel(enumClass = ServiceCustomerComboStatus::class, auto = true)
    var status: String? = null
)
