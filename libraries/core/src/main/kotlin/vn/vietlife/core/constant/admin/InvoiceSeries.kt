package vn.vietlife.core.constant.admin

enum class InvoiceType(val value: String) {
    ADDED_VALUE("Giá trị gia tăng"),
    SELL("Bán hàng"),
    SALE_PUBLIC_ASSETS("Bán tài sản công"),
    SALE_NATIONAL_RESERVE("Bán hàng dữ trữ quốc gia"),
    ELECTRONIC_WAREHOUSE_RELEASE("Chứng từ điện tử xuất kho"),
    OTHER("Khác");
    companion object {
        fun toMap(): Map<String, String> {
            return InvoiceType.entries.associate { it.name to it.value }
        }
    }

}

enum class InvoiceSeriesStatus(val value: String) {
    ACTIVE("Hoạt động"),
    CLOSED("Không hoạt động"),
    EXPIRED("Hết hạn");

    companion object {
        fun toMap(): Map<String, String> {
            return InvoiceSeriesStatus.entries.associate { it.name to it.value }
        }
    }
}