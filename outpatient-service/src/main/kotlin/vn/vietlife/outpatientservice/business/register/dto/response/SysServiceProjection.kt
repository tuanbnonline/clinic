package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.core.constant.Scope
import java.util.*

interface SysServiceProjection {
    fun getCodeAccounting(): String?
    fun getCode(): String?
    fun getCodeVnIns(): String?
    fun getCodeVnInsPrice(): String?
    fun getShortName(): String?
    fun getVnInsName(): String?
    fun getServiceGroupId(): UUID?
    fun getServiceGroupCode(): String?
    fun getIsLis(): Boolean?
    fun getIsOutService(): Boolean?
    fun getSpeciality(): UUID?
    fun getUnit(): UUID?
    fun getOnTheSpot(): Boolean?
    fun getTestParameter(): Boolean?
    fun getTypeProcedureSurgery(): UUID?
    fun getTimeProcess(): Int?

    fun getScope(): Scope?
    fun getSeparatePrint(): Boolean?
    fun getIsPacs(): Boolean?
    fun getName(): String?
    fun getGroupMachineService(): String?
}
