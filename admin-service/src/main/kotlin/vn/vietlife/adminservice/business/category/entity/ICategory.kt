package vn.vietlife.adminservice.business.category.entity

import kotlin.reflect.KClass

interface ICategory {
    var id: Long?
}

interface ICategoryCanDelete : ICategory {
    var isDeleted: Boolean
}

enum class CategoryType(val categoryClass: KClass<out ICategory>) {
    SERVICE_GROUP(ServiceGroup::class),
    SERVICE(Service::class),
    SERVICE_PRICE(ServicePrice::class),
    SERVICE_PRICE_DETAIL(ServicePriceDetail::class),
    SERVICE_PRICE_HISTORY(ServicePriceHistory::class),
    SERVICE_TESTDETAIL(ServiceTestdetail::class),
    EMPLOYEE(Employee::class),
    EMPLOYEE_SPECIALTY(EmployeeSpecialty::class),

    EMPLOYEE_PARTNER_SALE(EmployeePartnerSale::class),
    EMPLOYEE_PARTNER_ORG(EmployeePartnerOrg::class),
    SPECS_PARTNER(SpecsPartner::class),
    USER(User::class),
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
    MEDICINE_TYPE(MedicineType::class),
    MEDICINE_GROUP(MedicineGroup::class),
    ACTIVE_INGREDIENT(ActiveIngredient::class),
    MEDICINE(Medicine::class),
    MEDICINE_ICD(MedicineIcd::class),
    MEDICINE_INTERACTION(Medicine::class),
    ICD_CHAPTER(IcdChapter::class),
    ICD_GROUP(IcdGroup::class),
    ICD(Icd::class)
    ;
}