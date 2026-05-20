package vn.vietlife.core.constant

enum class StockDocPurpose(
    val code: String,
    val generateFixCode: String? = null,
) {
    //Xuất bán lẻ nhà thuốc
    XBLNT("X02","XBL"),

    //Nhập mua nhà cung cấp
    NMNCC("N01"),
    N02("N02"),

    //Xuất thanh lý
    XTL("X06"),

    //Ngoại trú trả thuốc
    NGTT("N04"),

    //Nội trú trả thuốc
    NTT("N03"),

    //Khách mua lẻ, khám ngoại trú hoàn trả thuốc
    LNTTT("N05"),

    //Nhập số dư đầu kì
    NSDDK("N06", generateFixCode = "NSDDK"),


    N07("N07"),

    //Xuất tiêu hao
    XTH("X10", "XTH"),

    //Xuất bán bệnh nhân ngoại trú
    XBBNNT("X01","XBL"),
    X03("X03"),

    //Xuất sử dụng
    XSD("X04"),

    //Phiếu điều chuyển
    XNB("X05"),
    XDCCS("X11"),

    //Nhap dieu chuyen co so
    NDCCS("N08"),

    //Xuất hủy
    XH("X07"),
    DCGKK("X08"),
    X09("X09"),
    X08("X08"),
    D01("D01"),

    //Phiếu lĩnh hóa chất
    PLHC("PLHC"),

    //Phiếu lĩnh thuốc thường
    PLTT("PLTT"),

    //Phiếu lĩnh thuốc gây nghiện
    PLTGN("PLTGN"),

    //Phiếu lĩnh thuốc huướng thần
    PLTHT("PLTHT"),

    //Phiếu lĩnh vật tư
    PLVT("PLVT"),

    //Phiếu lĩnh thuốc độc
    PLTD("PLTD"),

    //Phieu điều chỉnh tăng kiểm kê
    KKT(code = "DCTKK"),

    //Phieu điều chỉnh giảm kiểm kê
    KKG(code = "DCGKK")

}