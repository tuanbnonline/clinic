package vn.vietlife.core.constant

enum class FixedCategoryCode(
    val code: String,
) {
    EXAMINATION_CODE("KB"),
    HR_GROUP_COLLABORATING_CODE("HT"),

    PHARMA_TYPE_MEDICINE_CODE("T"),
    PHARMA_TYPE_CONSUMABLE_CODE("VT"),

    FEE_PAID_STATUS_CODE("PAID"),

    EMPLOYEE_DOCTOR_TITLE_CODE("BS"),

    //Đối tác
    COOPERATE_CODE("DTA"),

    //Pharma class
    PHARMA_CLASS_FUNCTIONAL_FOOD_CODE("TPCN"),
    PHARMA_CLASS_NARCOTIC_DRUG_CODE("GN"),
    PHARMA_CLASS_PSYCHOTROPIC_DRUG_CODE("HT"),
    PRIMARY_DOCTOR("BSC"),

    //Loại chương trình khuyến mại
    PROMOTION_SERVICE("KMDV"),
    PROMOTION_PHARMA("KMDP"),
}