package vn.vietlife.reportservice.pharma.dto.projection

interface StockSupplierProjection : StockDocumentBaseProjection {
    val storageInName: String?
    val storageInAddress: String?
    val phoneNumber: String?

    val supplierName: String?
    val supplierAddress: String?
    val supplierPhoneNumber: String?
    val storageIn: String?
    val currency: String?
    val receiverName: String?


}