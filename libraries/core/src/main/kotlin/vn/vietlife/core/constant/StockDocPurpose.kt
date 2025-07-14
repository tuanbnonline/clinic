package vn.vietlife.core.constant

enum class StockDocPurpose(
    val code: String,
) {
    //Xuất bán lẻ nhà thuốc
    XBLNT("X02"),

    //Nhập mua nhà cung cấp
    NMNCC("N01"),
    N02("N02"),

    //Xuất thanh lý
    XTL("X06"),
    N04("N04"),
    N03("N03"),
    N05("N05"),
    N06("N06"),

    //Xuất hủy
    XH("N07"),
    X01("X01"),
    X03("X03"),
    X04("X04"),

    //Phiếu điều chuyển
    XNB("X05"),
    X07("X07"),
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

}