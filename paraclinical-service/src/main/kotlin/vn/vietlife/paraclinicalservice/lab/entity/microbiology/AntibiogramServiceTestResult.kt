package vn.vietlife.paraclinicalservice.lab.entity.microbiology

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.Comment
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.DoiTuongXNViSinhVatEnumType
import vn.vietlife.core.config.enum.KQKhangSinhDoEnumType
import vn.vietlife.core.constant.paraclinical.DoiTuongXNViSinhVat
import vn.vietlife.core.constant.paraclinical.KQKhangSinhDo
import vn.vietlife.paraclinicalservice.lab.entity.AbstractServiceTestResult
import java.util.*

@Comment("Lưu trị số kết quả Bảng Kháng sinh đồ ")
@Entity
@Table(schema = "hms", name = "antibiogram_service_test_result")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
//XNVS Khan Sinh Do
class AntibiogramServiceTestResult(
    @Comment("Tên kháng sinh")
    var antibioticName: String? = null,

    @Comment("Kết quả vị trí thứ 1, chọn từ enum: S/I/R")
    @Type(KQKhangSinhDoEnumType::class)
    @Column(columnDefinition = "hms.kq_khang_sinh_do")
    var order1: KQKhangSinhDo? = null,

    @Type(KQKhangSinhDoEnumType::class)
    @Column(columnDefinition = "hms.kq_khang_sinh_do")
    var order2: KQKhangSinhDo? = null,

    @Type(KQKhangSinhDoEnumType::class)
    @Column(columnDefinition = "hms.kq_khang_sinh_do")
    var order3: KQKhangSinhDo? = null,

    @Type(KQKhangSinhDoEnumType::class)
    @Column(columnDefinition = "hms.kq_khang_sinh_do")
    var order4: KQKhangSinhDo? = null,
) : AbstractServiceTestResult()