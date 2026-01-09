package vn.vietlife.adminservice.business.auth.service

/**
 * Phân tích Component (Menu) -> API Service -> Entity -> @ResourceDef
 * 
 * Logic:
 * 1. Từ component key (menu code) -> xác định API service được sử dụng
 * 2. Từ API service -> tìm các method POST/PUT/PATCH
 * 3. Từ API endpoint -> suy ra entity tác động
 * 4. Đảm bảo entity có @ResourceDef
 * 5. Map menu với Resource từ @ResourceDef của entity
 */
object ComponentEntityAnalyzer {
    
    /**
     * Mapping từ Component key (Menu code) -> API Service -> Entity Resource Code
     * 
     * Được xác định từ:
     * - Component sử dụng API service nào
     * - API service có method POST/PUT/PATCH nào
     * - API endpoint tương ứng với entity nào
     */
    private val componentToEntityMapping: Map<String, String> = mapOf(
        // User Management
        "USER_MANAGEMENT" to "USER", // UserApiService.saveUser() -> /user -> User entity
        "USER_MANAGEMENT.NEW" to "USER",
        "USER_MANAGEMENT.EDIT" to "USER",
        "USER_MANAGEMENT.SITE_DEPARTMENT_ROLE" to "USER", // UserApiService.saveUserSiteDepartmentsRoles()
        "SITE_DEPARTMENT_ROLE_USER" to "USER", // Site department role user -> User entity
        
        // Department Management
        "DEPARTMENT_MANAGEMENT" to "DEPARTMENT", // CategoryApiService.saveCategory('DEPARTMENT', ...) -> /common/category/DEPARTMENT -> Department entity
        "DEPARTMENT_MANAGEMENT.NEW" to "DEPARTMENT",
        "DEPARTMENT_MANAGEMENT.EDIT" to "DEPARTMENT",
        "DEPARTMENT_STORAGE" to "DEPARTMENT_STORAGE",
        "NEW_DEPARTMENT" to "DEPARTMENT", // New department -> Department entity
        "EDIT_DEPARTMENT" to "DEPARTMENT", // Edit department -> Department entity
        
        // Customer Management
        "CUSTOMER_MANAGEMENT" to "PATIENT", // CustomerApiService.createCustomer()/updateCustomer() -> /customers -> Patient entity
        "CUSTOMER_MANAGEMENT.NEW" to "PATIENT",
        "CUSTOMER_MANAGEMENT.EDIT" to "PATIENT",
        "CUSTOMER_MANAGEMENT.VIEW" to "PATIENT",
        "CUSTOMERS" to "PATIENT", // Customers -> Patient entity
        
        // Storage
        "STORAGE" to "STORAGE", // StorageApiService -> /storage -> Storage entity
        "STORAGE.LIST" to "STORAGE",
        "STORAGE.NEW" to "STORAGE",
        "STORAGE.EDIT" to "STORAGE",
        "STORAGE.CONFIG" to "STORAGE",
        "STORAGE_STOCK_QUANTITY" to "STORAGE",
        
        // Supplier
        "SUPPLIER" to "SUPPLIER", // SupplierApiService.createSupplier()/updateSuppliers() -> /suppliers -> Supplier entity
        "SUPPLIER.LIST" to "SUPPLIER",
        "SUPPLIER.NEW" to "SUPPLIER",
        "SUPPLIER.EDIT" to "SUPPLIER",
        
        // Stock Operations - tất cả dùng StockDocument entity
        "STOCK_TRANSFER" to "PHARMA_STOCK_DOCUMENT", // StockDocumentApiService -> StockDocument entity
        "STOCK_ISSUE" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_DRUG_DISPOSAL" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_CLEARANCE" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_SUPPLIER" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_PRESCRIPTION" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_RETURN" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_CONSUMPTION" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_WASTAGE" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_CARD" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_EXPIRATION_WARNING" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_IO_SUMMARY" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_IO_DETAIL" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_PERIOD" to "PHARMA_STOCK_DOCUMENT",
        "STORAGE_PERIOD_BEGINNING" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_TRANSFER_SITE" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_INVENTORY_CHECK" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_FORECAST" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_FORECAST_CENTRAL" to "PHARMA_STOCK_DOCUMENT",
        "STOCK_FORECAST_SATELLITE" to "PHARMA_STOCK_DOCUMENT",
        
        // Payment
        "PAYMENT" to "FEE", // FeeApiService -> /fee -> Fee entity
        "PAYMENT.TABS" to "FEE",
        "PAYMENT.TABS.WAITING" to "FEE",
        "PAYMENT.TABS.PAY" to "FEE",
        "PAYMENT.TABS.COMPLETE" to "FEE",
        "PAYMENT.TABS.REFUND" to "FEE_RETURN", // FeeReturnApiService -> FEE_RETURN entity
        "PAYMENT.TABS.EXEMPTION" to "FEE_DISCOUNT", // FeeDiscountApiService -> FEE_DISCOUNT entity
        "PAYMENT.TABS.EXPENSES" to "FEE_EXPENSE", // FeeExpenseApiService -> FEE_EXPENSE entity
        "PAYMENT.TABS.INCOME" to "FEE_ADVANCE", // FeeAdvanceApiService -> FEE_ADVANCE entity
        
        // Register
        "REGISTER" to "REGISTER", // RegisterApiService -> /register -> RegisterEntity
        "REGISTER.LIST" to "REGISTER",
        "REGISTER.NEW" to "REGISTER",
        "REGISTER.EDIT" to "REGISTER",
        "STANDALONE_SERVICE" to "REGISTER_SERVICE", // RegisterServiceApiService -> RegisterServiceEntity
        
        // Prescription Template
        "PRESCRIPTION_TEMPLATE" to "PHARMA_TEMPLATE", // PharmaTemplateApiService -> /pharma-template -> PharmaTemplate entity
        "PRESCRIPTION_TEMPLATE.NEW" to "PHARMA_TEMPLATE",
        "PRESCRIPTION_TEMPLATE.EDIT" to "PHARMA_TEMPLATE",
        "NEW_PRESCRIPTION_TEMPLATE" to "PHARMA_TEMPLATE", // New prescription template -> PharmaTemplate entity
        "EDIT_PRESCRIPTION_TEMPLATE" to "PHARMA_TEMPLATE", // Edit prescription template -> PharmaTemplate entity
        
        // Role & Permission
        "ROLE_USER_MENU_ACTIONS" to "ROLE", // RoleApiService -> /role -> Role entity
        "DYNAMIC_CATEGORY_MANAGEMENT.ROLE.CONFIG" to "ROLE",
        "CONFIG_ROLE_USER_PERMISSION" to "ROLE", // Config role user permission -> Role entity
        "CONFIG_ROLE" to "ROLE", // Config role -> Role entity
        
        // Resource Policy
        "RESOURCE_POLICY_MANAGEMENT" to "RESOURCE_POLICY", // ResourcePolicyApiService.createPolicy()/updatePolicy() -> /resource-policy -> ResourcePolicy entity
        "RESOURCE_POLICY_MANAGEMENT.NEW" to "RESOURCE_POLICY",
        "RESOURCE_POLICY_MANAGEMENT.EDIT" to "RESOURCE_POLICY",
        "RESOURCE_POLICY_MANAGEMENT.CONFIG" to "RESOURCE_POLICY",
        "RESOURCE_POLICY_MANAGEMEN_CONFIG" to "RESOURCE_POLICY", // Resource policy management config -> ResourcePolicy entity
        
        // Service
        "DEPARTMENT_SERVICE" to "SERVICE", // ServiceApiService -> /service -> Service entity
        "DYNAMIC_CATEGORY_MANAGEMENT.SERVICE_COMBO.CONFIG" to "SERVICE_COMBO", // ServiceComboApiService -> ServiceCombo entity
        "DYNAMIC_CATEGORY_MANAGEMENT.SERVICE_TEMPLATE.CONFIG" to "SERVICE_TEMPLATE", // ServiceTemplateApiService -> ServiceTemplate entity
        "CONFIG_SERVICE_TEMPLATE" to "SERVICE_TEMPLATE", // Config service template -> ServiceTemplate entity
        "CONFIG_SERVICE_COMBO" to "SERVICE_COMBO", // Config service combo -> ServiceCombo entity
        "SERVICE-DEPT" to "SERVICE_DEPT", // Service dept -> ServiceDept entity
        
        // Protocol
        "DYNAMIC_CATEGORY_MANAGEMENT.PROTOCOL.CONFIG" to "PROTOCOL", // ProtocolApiService -> /protocol -> Protocol entity
        "PROTOCOL.MAPPING_SERVICE" to "PROTOCOL",
        "PROTOCOL.MAPPING_SURVEY" to "SURVEY", // SurveyApiService -> /survey -> Survey entity
        "MAPPING_SERVICE_PROTOCOL" to "PROTOCOL", // Mapping service protocol -> Protocol entity
        "MAPPING_SURVEY_PROTOCOL" to "PROTOCOL", // Mapping survey protocol -> Protocol entity
        "CONFIG_PROTOCOL" to "PROTOCOL", // Config protocol -> Protocol entity
        
        // Promotion
        "VOUCHER" to "VOUCHER", // VoucherApiService -> /voucher -> Voucher entity
        "PROMOTION" to "PROMOTION", // PromotionProgramApiService -> /promotion -> PromotionProgram entity
        "MEMBERSHIP_CARD" to "MEMBERSHIP_CARD", // MembershipCardApiService -> /membership-card -> MembershipCard entity
        
        // Appointment
        "APPOINTMENT_MANAGEMENT" to "APPOINTMENT", // AppointmentApiService.createAppointment() -> /appointments -> Appointment entity
        "APPOINTMENT_MANAGEMENT.LIST" to "APPOINTMENT",
        "APPOINTMENT_MANAGEMENT.NEW" to "APPOINTMENT",
        "APPOINTMENT_MANAGEMENT.EDIT" to "APPOINTMENT",
        "LIST_APPOINTMENT" to "APPOINTMENT", // List appointment -> Appointment entity
        "NEW_APPOINTMENT" to "APPOINTMENT", // New appointment -> Appointment entity
        "EDIT_APPOINTMENT" to "APPOINTMENT", // Edit appointment -> Appointment entity
        
        // Examination
        "EXAMINATION" to "EXAMINATION", // ExaminationApiService -> Examination entity
        "EXAMINATION.REGISTER" to "EXAMINATION",
        "EXAMINATION.REGISTER.EXAM" to "EXAMINATION",
        "EXAM_OUT_PATIENT" to "EXAMINATION", // Exam out patient -> Examination entity
        
        // Nursing
        "NURSING" to "NURSING", // ExaminationApiService.saveNursing() -> /nursing -> Nursing entity
        "NURSING.LIST" to "NURSING",
        "NURSING.FILTER" to "NURSING",
        "NURSING.DETAIL" to "NURSING",
        
        // Vital Sign
        "VITAL_SIGN_MANAGEMENT" to "VITAL_SIGN", // VitalSignApiService.saveVitalSign() -> /vital-sign -> VitalSignEntity
        "VITAL_SIGN_MANAGEMENT.LIST" to "VITAL_SIGN",
        "VITAL_SIGN_MANAGEMENT.DETAIL" to "VITAL_SIGN",
        "LIST_VITAL_SIGN" to "VITAL_SIGN", // List vital sign -> VitalSign entity
        "DETAIL_VITAL_SIGN" to "VITAL_SIGN", // Detail vital sign -> VitalSign entity
        
        // Pharma
        "PHARMA" to "PHARMA", // PharmaApiService -> /pharma -> Pharma entity (đã có @ResourceDef)
        "PHARMA.LIST" to "PHARMA",
        "PHARMA.NEW" to "PHARMA",
        "PHARMA.EDIT" to "PHARMA",
        "PHARMA.VIEW" to "PHARMA",
        
        // Service Price
        "SERVICE_PRICE" to "SERVICE_PRICE", // ServicePriceApiService.createServicePrice() -> /service-price -> ServicePrice entity
        "SERVICE_PRICE.LIST" to "SERVICE_PRICE",
        "SERVICE_PRICE.NEW" to "SERVICE_PRICE",
        "SERVICE_PRICE.EDIT" to "SERVICE_PRICE",
        "SERVICE_PRICE.DETAILS" to "SERVICE_PRICE",
        "SERVICE_PRICE.DETAILS.VIEW" to "SERVICE_PRICE",
        "SERVICE_PRICE.DETAILS.EDIT" to "SERVICE_PRICE",
        
        // Pharma Price
        "PHARMA_PRICE" to "PHARMA_PRICE", // PharmaPriceApiService.createPharmaPrice() -> /pharma-price -> PharmaPrice entity
        "PHARMA_PRICE.LIST" to "PHARMA_PRICE",
        "PHARMA_PRICE.NEW" to "PHARMA_PRICE",
        "PHARMA_PRICE.EDIT" to "PHARMA_PRICE",
        "PHARMA_PRICE.VIEW" to "PHARMA_PRICE",
        "PHARMA_PRICE.DETAILS.EDIT" to "PHARMA_PRICE",
        "PHARMA_PRICE.DETAILS.VIEW" to "PHARMA_PRICE",
        
        // Price Policy
        "PRICE_POLICY" to "PRICE_POLICY", // PricePolicyApiService.createPricePolicy() -> /price-policies -> PricePolicy entity
        "PRICE_POLICY.LIST" to "PRICE_POLICY",
        "PRICE_POLICY.NEW" to "PRICE_POLICY",
        "PRICE_POLICY.NEW.GENERAL" to "PRICE_POLICY",
        "PRICE_POLICY.NEW.DETAILS" to "PRICE_POLICY",
        "PRICE_POLICY.EDIT" to "PRICE_POLICY",
        "PRICE_POLICY.EDIT.GENERAL" to "PRICE_POLICY",
        "PRICE_POLICY.EDIT.DETAILS" to "PRICE_POLICY",
        
        // Service Customer Combo
        "SERVICE_CUSTOMER_COMBO" to "SERVICE_COMBO_CUSTOMER", // ServiceCustomerComboApiService.createServiceCustomerCombo() -> /service-customer-combos -> ServiceComboCustomer entity
        "SERVICE_CUSTOMER_COMBO.LIST" to "SERVICE_COMBO_CUSTOMER",
        "SERVICE_CUSTOMER_COMBO.NEW" to "SERVICE_COMBO_CUSTOMER",
        "SERVICE_CUSTOMER_COMBO.EDIT" to "SERVICE_COMBO_CUSTOMER",
        "SERVICE_CUSTOMER_COMBO.DETAILS" to "SERVICE_COMBO_CUSTOMER",
        
        // Invoice
        "INVOICE_HEADER" to "INVOICE_HEADER", // InvoiceHeaderApiService.save() -> /invoice-header -> InvoiceHeader entity
        "INVOICE_HEADER.TABS" to "INVOICE_HEADER",
        "INVOICE_HEADER.TABS.LIST" to "INVOICE_HEADER",
        "INVOICE_HEADER.TABS.DETAIL" to "INVOICE_HEADER",
        "INVOICE_ORG" to "INVOICE_ORG", // InvoiceOrgApiService.save() -> /invoice-org -> InvoiceOrg entity
        "INVOICE_ORG.LIST" to "INVOICE_ORG",
        "INVOICE_ORG.NEW" to "INVOICE_ORG",
        "INVOICE_ORG.EDIT" to "INVOICE_ORG",
        "INVOICE_SERIES" to "INVOICE_SERIES", // InvoiceSeriesApiService.save() -> /invoice-series -> InvoiceSeries entity
        "INVOICE_SERIES.LIST" to "INVOICE_SERIES",
        
        // Exam Template
        "EXAM_TEMPLATE" to "EXAM_TEMPLATE", // ExamTemplateApiService.create() -> /exam-template -> ExamTemplate entity
        "EXAM_TEMPLATE.LIST" to "EXAM_TEMPLATE",
        "EXAM_TEMPLATE.NEW" to "EXAM_TEMPLATE",
        "EXAM_TEMPLATE.EDIT" to "EXAM_TEMPLATE",
        "EXAM_TEMPLATE.VIEW" to "EXAM_TEMPLATE",
        
        // Paracli Result Template
        "PARACLI_RESULT_TEMPLATE" to "PARACLI_RESULT_TEMPLATE", // ParacliResultTemplateApiService.create() -> /paracli-result-template -> ParacliResultTemplate entity
        "PARACLI_RESULT_TEMPLATE.TABS" to "PARACLI_RESULT_TEMPLATE",
        "PARACLI_RESULT_TEMPLATE.TABS.LIST" to "PARACLI_RESULT_TEMPLATE",
        "PARACLI_RESULT_TEMPLATE.TABS.ADD" to "PARACLI_RESULT_TEMPLATE",
        "PARACLI_RESULT_TEMPLATE.TABS.EDIT" to "PARACLI_RESULT_TEMPLATE",
        
        // Diagnostic Image
        "DIAGNOSTIC_IMAGE" to "SERVICE_RESULT", // ServiceResultApiService -> ServiceResultHeader entity (đã có @ResourceDef)
        "DIAGNOSTIC_IMAGE.TABS" to "SERVICE_RESULT",
        "DIAGNOSTIC_IMAGE.TABS.WAITING" to "SERVICE_RESULT",
        "DIAGNOSTIC_IMAGE.TABS.SERVICE-RESULT" to "SERVICE_RESULT",
        "DIAGNOSTIC_IMAGE.TABS.SERVICE-RESULT.EDIT" to "SERVICE_RESULT",
        "DIAGNOSTIC_IMAGE.TABS.SERVICE-RESULT.DETAIL" to "SERVICE_RESULT",
        "DIAGNOSTIC_IMAGE.TABS.COMPLETE" to "SERVICE_RESULT",
        "DIAGNOSTIC_IMAGE.TABS.CONSUMABLE" to "SERVICE_RESULT",
        "diagnostic-imaging" to "SERVICE_RESULT", // Diagnostic imaging (kebab-case) -> ServiceResult entity
        
        // Functional Test
        "FUNCTIONAL_TEST" to "SERVICE_RESULT", // ServiceResultApiService -> ServiceResultHeader entity
        "FUNCTIONAL_TEST.TABS" to "SERVICE_RESULT",
        "FUNCTIONAL_TEST.TABS.WAITING" to "SERVICE_RESULT",
        "FUNCTIONAL_TEST.TABS.SERVICE-RESULT" to "SERVICE_RESULT",
        "FUNCTIONAL_TEST.TABS.SERVICE-RESULT.EDIT" to "SERVICE_RESULT",
        "FUNCTIONAL_TEST.TABS.SERVICE-RESULT.DETAIL" to "SERVICE_RESULT",
        "FUNCTIONAL_TEST.TABS.COMPLETE" to "SERVICE_RESULT",
        "FUNCTIONAL_TEST.TABS.CONSUMABLE" to "SERVICE_RESULT",
        "functional-test" to "SERVICE_RESULT", // Functional test (kebab-case) -> ServiceResult entity
        
        // Test Result
        "TEST_RESULT" to "SERVICE_RESULT", // ServiceResultApiService -> ServiceResultHeader entity
        "TEST_RESULT.TABS" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.WAITING" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.RECEPTION" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.RESULT" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.OTHER" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.OUTSOURCE" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.COMPLETE" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.HISTORY" to "SERVICE_RESULT",
        "TEST_RESULT.TABS.RECEPTION_SAMPLE" to "SERVICE_RESULT",
        "test-result" to "SERVICE_RESULT", // Test result (kebab-case) -> ServiceResult entity
        
        // Surgery Procedure
        "SURGERY_PROCEDURE" to "SURGERY_REPORT", // SurgeryProcedureApiService.createSurgeryProcedureResult() -> /surgery-procedure -> SurgeryReport entity
        "SURGERY_PROCEDURE.TABS" to "SURGERY_REPORT",
        "SURGERY_PROCEDURE.TABS.LIST" to "SURGERY_REPORT",
        "SURGERY_PROCEDURE.TABS.NEW" to "SURGERY_REPORT",
        "SURGERY_PROCEDURE.TABS.EDIT" to "SURGERY_REPORT",
        
        // Inventory Check
        "INVENTORY_CHECK" to "INVENTORY_CHECK", // InventoryCheckApiService.createInventoryCheck() -> /inventory-checks -> InventoryCheck entity
        "INVENTORY_CHECK.LIST" to "INVENTORY_CHECK",
        "INVENTORY_CHECK.NEW" to "INVENTORY_CHECK",
        "INVENTORY_CHECK.EDIT" to "INVENTORY_CHECK",
        "INVENTORY_CHECK.VIEW" to "INVENTORY_CHECK",
        
        // LIS Service Parameter
        "LIS_SERVICE_PARAMETER" to "SERVICE_RESULT", // MachineApiService -> Machine entity, nhưng LIS parameter là phần của ServiceResult
        "LIS_SERVICE_PARAMETER.TABS" to "SERVICE_RESULT",
        "LIS_SERVICE_PARAMETER.TABS.PARAMETER" to "SERVICE_RESULT",
        "LIS_SERVICE_PARAMETER.TABS.MACHINE" to "MACHINE", // MachineApiService -> Machine entity
        "lis-service-parameter" to "SERVICE_RESULT", // LIS service parameter (kebab-case) -> ServiceResult entity
        
        // Pharma Standard
        "STORAGE_PHARMA_STANDARD" to "PHARMA_STANDARD", // PharmaStandardApiService.createStoragePharmaStandard() -> /storage-pharma-standard -> StoragePharmaStandard entity
        "STORAGE_PHARMA_STANDARD.LIST" to "PHARMA_STANDARD",
        "STORAGE_PHARMA_STANDARD.NEW" to "PHARMA_STANDARD",
        "STORAGE_PHARMA_STANDARD.EDIT" to "PHARMA_STANDARD",
        "STORAGE_PHARMA_STANDARD.VIEW" to "PHARMA_STANDARD",
        "SERVICE_PHARMA_STANDARD" to "PHARMA_STANDARD", // PharmaStandardApiService.createServicePharmaStandard() -> /service-pharma-standard -> ServicePharmaStandard entity
        "SERVICE_PHARMA_STANDARD.LIST" to "PHARMA_STANDARD",
        "SERVICE_PHARMA_STANDARD.NEW" to "PHARMA_STANDARD",
        "SERVICE_PHARMA_STANDARD.EDIT" to "PHARMA_STANDARD",
        "SERVICE_PHARMA_STANDARD.VIEW" to "PHARMA_STANDARD",
        
        // Survey
        "SURVEY" to "SURVEY", // SurveyApiService.createSurvey() -> /survey -> Survey entity
        "SURVEY.LIST" to "SURVEY",
        "SURVEY.NEW" to "SURVEY",
        "SURVEY.EDIT" to "SURVEY",
        "SURVEY.VIEW" to "SURVEY",
        "SURVEY.CONFIG" to "SURVEY",
        "SURVEY.ANSWER" to "SURVEY",
        "SURVEY_RESPONSE" to "SURVEY", // SurveyAnswerApiService -> SurveyAnswer entity (cùng resource với Survey)
        "SURVEY_RESPONSE.LIST" to "SURVEY",
        "SURVEY_RESPONSE.VIEW" to "SURVEY",
        
        // Report
        "REPORT_DATA" to "REPORT", // Report service -> Report entity
        "REPORT_PAYMENT" to "REPORT",
        "CUSTOMER_REGISTER_LOOKUP" to "REPORT",
        "BC_CT_KM" to "REPORT",
        "REPORT_STOCK_STORAGE_SUMMARY" to "REPORT", // Báo cáo tồn kho tổng hợp
        "REPORT_STOCK_STORAGE_SUMMARY.LIST" to "REPORT",
        "REPORT_STOCK_STORAGE_DETAIL" to "REPORT", // Báo cáo tồn kho chi tiết
        "REPORT_STOCK_STORAGE_DETAIL.LIST" to "REPORT",
        "BCTK_VIENPHI" to "REPORT", // Báo cáo viện phí -> Report
        "BCTK_XUAT_DU_LIEU" to "REPORT", // Báo cáo xuất dữ liệu -> Report
        "BCTK_XDL" to "REPORT", // Báo cáo XDL -> Report
        
        // Config Category Management
        "CONFIG_CATEGORY_MANAGEMENT" to "CONFIG_CATEGORY", // ConfigCategoryApiService -> ConfigCategory entity
        "CONFIG_CATEGORY_MANAGEMENT.NEW" to "CONFIG_CATEGORY",
        "CONFIG_CATEGORY_MANAGEMENT.EDIT" to "CONFIG_CATEGORY",
        "CATEGORY_CONFIG" to "CONFIG_CATEGORY", // Category config -> ConfigCategory entity
        "NEW_CONFIG_CATEGORY" to "CONFIG_CATEGORY", // New config category -> ConfigCategory entity
        "EDIT_CONFIG_CATEGORY" to "CONFIG_CATEGORY", // Edit config category -> ConfigCategory entity
        
        // Menu Management
        "MENU.CONFIG" to "MENU", // MenuApiService -> Menu entity
        
        // Dynamic Category Management - map theo categoryCode
        // Các category chính đã có @ResourceDef sẽ được map tự động
        "DYNAMIC_CATEGORY_MANAGEMENT" to "CATEGORY", // CategoryApiService -> Category entity (generic, sẽ map theo categoryCode)
        "DYNAMIC_CATEGORY_MANAGEMENT.NEW" to "CATEGORY",
        "DYNAMIC_CATEGORY_MANAGEMENT.EDIT" to "CATEGORY",
        "DYNAMIC_CATEGORY_MANAGEMENT.CONFIG" to "CATEGORY",
        "DYNAMIC_CATEGORY_MANAGEMENT.STORAGE.CONFIG" to "STORAGE", // Storage config
        
        // Customer Price Type
        "CUSTOMER_PRICE_TYPE" to "CUSTOMER_PRICE_SERVICE", // CustomerPriceService entity (hoặc có thể là entity riêng)
        
        // Collaborating Doctor
        "COLLABORATING_DOCTOR" to "EMPLOYEE", // CollaboratingDoctorApiService -> Employee entity (bác sỹ hợp tác)
        "COLLABORATING_DOCTOR_ORG" to "EMPLOYEE", // EmployeePartnerOrg entity
        "COLLABORATING_DOCTOR_SALE" to "EMPLOYEE", // EmployeePartnerSale entity
        
        // Other Medical Service Orders
        "OTHER_MEDICAL_SERVICE_ORDERS_LIST" to "REGISTER_SERVICE", // OtherMedicalServiceOrdersListComponent -> RegisterService entity
        "other-medical-service-orders-list" to "REGISTER_SERVICE", // Other medical service orders list (kebab-case) -> RegisterService entity
        
        // Coordination
        "COORDINATION" to "REPORT", // Coordination thường là report/export, không có entity riêng
        "patient-coordination" to "REPORT", // Patient coordination -> Report
        
        // Pharma Type (Medicine Type)
        "NEW_MEDICINE_TYPE" to "PHARMA_TYPE", // New medicine type -> PharmaType entity
        "EDIT_MEDICINE_TYPE" to "PHARMA_TYPE", // Edit medicine type -> PharmaType entity
    )
    
    /**
     * Mapping từ categoryCode (từ menu code hoặc route param) -> Resource code
     * Sử dụng cho DYNAMIC_CATEGORY_MANAGEMENT
     */
    private val categoryCodeToResourceMapping: Map<String, String> = mapOf(
        // Category codes đã có @ResourceDef
        "SITE" to "SITE",
        "GUIDELINE" to "GUIDELINE",
        "ACTIVE_INGREDIENT" to "ACTIVE_INGREDIENT",
        "ICD_CHAPTER" to "ICD_CHAPTER",
        "GROUP_CATEGORY" to "GROUP_CATEGORY",
        "ICD" to "ICD",
        "CATEGORY" to "CATEGORY",
        "EXAM_REASON" to "EXAM_REASON",
        "FACILITY" to "FACILITY",
        "SERVICE_GROUP" to "SERVICE_GROUP",
        "PHARMA_TYPE" to "PHARMA_TYPE",
        "PHARMA_CATEGORY" to "PHARMA_CATEGORY",
        "PHARMA_CLASS" to "PHARMA_CLASS",
        "PHARMA_GROUP" to "PHARMA_GROUP",
        "ICD_GROUP" to "ICD_GROUP",
        "MENU_GROUP" to "MENU_GROUP",
        "PERMISSION" to "PERMISSION",
        "MENU" to "MENU",
        "SERVICE_TEMPLATE" to "SERVICE_TEMPLATE",
        "SERVICE_COMBO" to "SERVICE_COMBO",
        "STORAGE" to "STORAGE",
        "SERVICE_PRICE" to "SERVICE_PRICE",
        "ROLE" to "ROLE",
        "EMPLOYEE" to "EMPLOYEE",
        "SERVICE" to "SERVICE",
        "PHARMA" to "PHARMA",
        "SPECS_PARTNER" to "SPECS_PARTNER",
        "INSURANCE" to "INSURANCE",
        "BANKING" to "BANKING",
        "ADMINISTRATIVE_DIVISION" to "ADMINISTRATIVE_DIVISION",
        "SURVEY_TYPE" to "SURVEY_TYPE",
        "SURVEY_QUESTION" to "SURVEY_QUESTION",
        "SURVEY_OPTION" to "SURVEY_OPTION",
        "SUPPLIER_CONTACT" to "SUPPLIER_CONTACT",
        "EMPLOYEE_PARTNER_ORG" to "EMPLOYEE_PARTNER_ORG",
        "EMPLOYEE_PARTNER_SALE" to "EMPLOYEE_PARTNER_SALE",
        "EMPLOYEE_SPECIALTY" to "EMPLOYEE_SPECIALTY",
        "CUSTOMER_PRICE_SERVICE" to "CUSTOMER_PRICE_SERVICE",
        "CUSTOMER_PRICE_PHARMA" to "CUSTOMER_PRICE_PHARMA",
        "SERVICE_PARAMETER" to "SERVICE_PARAMETER",
        "SERVICE_MACHINE" to "SERVICE_MACHINE",
        "MED_ACTIVE_INGREDIENT" to "MED_ACTIVE_INGREDIENT",
        "MEDICINE_INTERACTION" to "MEDICINE_INTERACTION",
        "PHARMA_UNIT_CONVERSION" to "PHARMA_UNIT_CONVERSION",
        "SERVICE_ADDITIONAL_FEE" to "SERVICE_ADDITIONAL_FEE",
        "SERVICE_DEPT" to "SERVICE_DEPT",
        "DEPARTMENT_STORAGE" to "DEPARTMENT_STORAGE",
        "STORAGE_USER" to "STORAGE_USER",
        "STORAGE_PARENT" to "STORAGE_PARENT",
        "STORAGE_NORM" to "STORAGE_NORM",
        "STORAGE_PHARMA_TYPE" to "STORAGE_PHARMA_TYPE",
        "PROTOCOL" to "PROTOCOL",
    )
    
    /**
     * Lấy Resource code từ Component key (Menu code)
     * Dựa trên mapping: Component -> API Service -> Entity -> @ResourceDef
     */
    fun getResourceCodeFromComponentKey(componentKey: String): String? {
        // Lấy phần đầu tiên trước dấu chấm (nếu có)
        val mainKey = componentKey.split(".").first()
        
        // Tìm mapping trực tiếp
        val directMapping = componentToEntityMapping[componentKey]
        if (directMapping != null) {
            return directMapping
        }
        
        // Xử lý DYNAMIC_CATEGORY_MANAGEMENT với categoryCode
        // Pattern: DYNAMIC_CATEGORY_MANAGEMENT hoặc DYNAMIC_CATEGORY_MANAGEMENT.ACTION
        if (mainKey == "DYNAMIC_CATEGORY_MANAGEMENT") {
            // Nếu có categoryCode trong componentKey (ví dụ: DYNAMIC_CATEGORY_MANAGEMENT.SITE)
            val parts = componentKey.split(".")
            if (parts.size >= 2) {
                val categoryCode = parts[1]
                // Kiểm tra xem categoryCode có trong mapping không
                val categoryResource = categoryCodeToResourceMapping[categoryCode]
                if (categoryResource != null) {
                    return categoryResource
                }
            }
            // Nếu không có categoryCode cụ thể, trả về CATEGORY (generic)
            return "CATEGORY"
        }
        
        // Tìm mapping với main key
        val mainKeyMapping = componentToEntityMapping[mainKey]
        if (mainKeyMapping != null) {
            return mainKeyMapping
        }
        
        // Tìm mapping với pattern matching (cho các key có prefix)
        for ((key, resourceCode) in componentToEntityMapping) {
            if (componentKey.startsWith(key) || key.startsWith(mainKey)) {
                return resourceCode
            }
        }
        
        return null
    }
    
    /**
     * Kiểm tra xem component key có mapping với entity không
     */
    fun hasMapping(componentKey: String): Boolean {
        return getResourceCodeFromComponentKey(componentKey) != null
    }
    
    /**
     * Lấy danh sách tất cả các entity resource code được sử dụng
     */
    fun getAllEntityResourceCodes(): Set<String> {
        return componentToEntityMapping.values.toSet()
    }
}

