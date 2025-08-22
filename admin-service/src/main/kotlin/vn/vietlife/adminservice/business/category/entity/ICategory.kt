package vn.vietlife.adminservice.business.category.entity

import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.auth.entity.Resource
import vn.vietlife.adminservice.business.auth.entity.Role
import vn.vietlife.adminservice.business.protocol.entity.Protocol
import vn.vietlife.adminservice.business.protocol.entity.ProtocolConfig
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.business.protocol.entity.ServiceComboDetail
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplate
import vn.vietlife.adminservice.business.protocol.entity.ServiceTemplateDetail
import java.util.*
import kotlin.reflect.KClass

interface ICategory {
    var id: UUID?
}

interface ICategoryCanDelete : ICategory {
    var isDeleted: Boolean?
}

interface ICategoryHasCode : ICategory {
    var code: String?
}

enum class CategoryType(val categoryClass: KClass<out ICategory>) {
    SERVICE_GROUP(ServiceGroup::class),
    SERVICE(Service::class),
    SERVICE_PRICE(ServicePrice::class),
    SERVICE_REF_RANGE(ServiceRefRange::class),
    EMPLOYEE(Employee::class),
    EMPLOYEE_SPECIALTY(EmployeeSpecialty::class),

    EMPLOYEE_PARTNER_SALE(EmployeePartnerSale::class),
    EMPLOYEE_PARTNER_ORG(EmployeePartnerOrg::class),
    SPECS_PARTNER(SpecsPartner::class),

    //    USER(User::class),
    ROLE(Role::class),
    USER_ROLE(UserRole::class),
    USER_SITE(UserSite::class),
    USER_DEPT(UserDept::class),
    DEPARTMENT(Department::class),
    SERVICE_DEPT(ServiceDept::class),
    GROUP_CATEGORY(GroupCategory::class),
    CATEGORY(Category::class),
    FACILITY(Facility::class),
    SITE(Site::class),
    STORAGE(Storage::class),
    PHARMA_TYPE(PharmaType::class),
    PHARMA_GROUP(PharmaGroup::class),
    PHARMA_CLASS(PharmaClass::class),
    PHARMA_CATEGORY(PharmaCategory::class),
    ACTIVE_INGREDIENT(ActiveIngredient::class),
    MED_ACTIVE_INGREDIENT(MedActiveIngredient::class),
    PHARMA(Pharma::class),
    PHARMA_PRICE(PharmaPrice::class),
    MEDICINE_INTERACTION(MedicineInteraction::class),

    //    MEDICINE_INTERACTION(::class),
    ICD_CHAPTER(IcdChapter::class),
    ICD_GROUP(IcdGroup::class),
    ICD(Icd::class),
    EXAM_REASON(ExamReason::class),

    PROTOCOL(Protocol::class),
    PROTOCOL_CONFIG(ProtocolConfig::class),
    SERVICE_COMBO(ServiceCombo::class),
    SERVICE_COMBO_DETAIL(ServiceComboDetail::class),
    SERVICE_TEMPLATE(ServiceTemplate::class),
    SERVICE_TEMPLATE_DETAIL(ServiceTemplateDetail::class),

    SURVEY_TYPE(SurveyType::class),
    SURVEY(Survey::class),
    SURVEY_QUESTION(SurveyQuestion::class),
    SURVEY_OPTION(SurveyOption::class),

    GUIDELINE(Guideline::class),
    MENU(Menu::class),
    MENU_GROUP(MenuGroup::class),
    PERMISSION(Permission::class),
    ACTION(Action::class),
    RESOURCE(Resource::class),
    LAB_MACHINE(Resource::class),
}