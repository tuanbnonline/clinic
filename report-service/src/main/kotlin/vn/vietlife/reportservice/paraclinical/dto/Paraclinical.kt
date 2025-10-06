package vn.vietlife.reportservice.paraclinical.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface RadiologyPrintRes {
    var serviceResultRadiologyId: UUID?
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var age: String?
    var gender: String?
    var fullAddress: String?
    var userOrder: String?
    var orderAt: LocalDateTime?
    var serviceName: String?
    var description: String?
    var conclusion: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
}

interface FunctionTestPrintRes {
    var serviceResultFunctionTestId: UUID?
    var customerCode: String?
    var registerCode: String?
    var customerName: String?
    var age: String?
    var gender: String?
    var fullAddress: String?
    var userOrder: String?
    var orderAt: LocalDateTime?
    var serviceName: String?
    var description: String?
    var conclusion: String?
    var siteName: String?
    var siteAddress: String?
    var sitePhone: String?
    var siteEmail: String?
    var siteFax: String?
}