package vn.vietlife.pharmaservice.business.pharma.dto.response.stockiodetail

import java.math.BigDecimal
import java.util.*

interface StockIODetailProjection {
    fun getId(): UUID?
    fun getCombineId(): String?

    fun getPharmaId(): UUID?
    fun getPharmaCode(): String?
    fun getPharmaName(): String?
    fun getUnitId(): UUID?
    fun getUnitName(): String?

    fun getBatchNumber(): String?
    fun getReceiptCode(): String?
    fun getReceiptId(): UUID?
    fun getPriceCost(): BigDecimal?
    fun getPriceSell(): BigDecimal?

    //SL ton dau
    fun getQuantityBefore(): Double?

    //Thanh tien ton dau
    fun getTotalAmountBefore(): BigDecimal?

    //SL tong nhap
    fun getQuantityIn(): Double?

    //Thanh tien tong nhap
    fun getTotalAmountIn(): BigDecimal?

    //SL tong xuat
    fun getQuantityOut(): Double?

    //Thanh tien tong xuat
    fun getTotalAmountOut(): BigDecimal?

    //SL ton cuoi
    fun getQuantityAfter(): Double?

    //Thanh tien ton cuoi
    fun getTotalAmountAfter(): BigDecimal?

}