package vn.vietlife.architecture

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.core.importer.ImportOption
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.jupiter.api.Test

/**
 * Hàng rào ranh giới module — Phase 0 của kế hoạch hợp nhất kiến trúc.
 *
 * Nguyên tắc: module nghiệp vụ KHÔNG được chạm entity/repository của module khác;
 * mọi giao tiếp chéo đi qua interface hợp đồng (hiện tại: Feign trong libraries/utils,
 * sau P2: port trong his-core/api-internal).
 *
 * P0: các rule dưới đây phản ánh hiện trạng đúng (payment và outpatient là 2 deployable
 * riêng, không phụ thuộc compile-time) — chạy PASS để làm khuôn. Khi gộp vào his-core (P2),
 * chính các rule này trở thành hàng rào thật giữa modules.payment và modules.outpatient.
 */
class ModuleBoundaryTest {

    private val classes = ClassFileImporter()
        .withImportOption(ImportOption.DoNotIncludeTests())
        .importPackages("vn.vietlife")

    @Test
    fun `payment khong duoc cham entity-repository cua outpatient`() {
        noClasses()
            .that().resideInAPackage("..paymentservice..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                "..outpatientservice..entity..",
                "..outpatientservice..repository..",
            )
            .because("payment chỉ được gọi outpatient qua interface hợp đồng (Feign/port), không chạm dữ liệu")
            .check(classes)
    }

    @Test
    fun `outpatient khong duoc cham entity-repository cua payment`() {
        noClasses()
            .that().resideInAPackage("..outpatientservice..")
            .should().dependOnClassesThat()
            .resideInAnyPackage(
                "..paymentservice..entity..",
                "..paymentservice..repository..",
            )
            .because("outpatient chỉ được gọi payment qua interface hợp đồng (Feign/port), không chạm dữ liệu")
            .check(classes)
    }

    // P2: trong his-core, payment↔outpatient phải đi qua api-internal — cấm quay lại Feign nội bộ
    @Test
    fun `payment khong duoc dung lai OutpatientClient Feign`() {
        noClasses()
            .that().resideInAPackage("..paymentservice..")
            .should().dependOnClassesThat()
            .haveFullyQualifiedName("vn.vietlife.utils.feign.common.OutpatientClient")
            .because("trong his-core, payment gọi outpatient qua OutpatientInternalApi (cùng transaction), không qua HTTP")
            .check(classes)
    }

    @Test
    fun `outpatient khong duoc dung lai PaymentClient Feign`() {
        noClasses()
            .that().resideInAPackage("..outpatientservice..")
            .should().dependOnClassesThat()
            .haveFullyQualifiedName("vn.vietlife.utils.feign.common.PaymentClient")
            .because("trong his-core, outpatient gọi payment qua PaymentInternalApi (cùng transaction), không qua HTTP")
            .check(classes)
    }

    // TODO(P3): khi kéo pharma/paraclinical/customer/admin vào his-core, thêm cặp rule tương ứng
}
