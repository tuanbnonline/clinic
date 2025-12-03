package vn.vietlife.utils.aspect

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraint
import vn.vietlife.utils.validator.commons.multipartfile.FileUploadConstraintList
import vn.vietlife.utils.validator.commons.multipartfile.FileValidationService
import java.lang.reflect.Field
import java.util.concurrent.ConcurrentHashMap

@Aspect
@Component
class FileValidationAspect(
    private val fileValidationService: FileValidationService,
) {
    //Tác giả: GEMINI

    // Cache: Map từ Class của DTO đến List các Field cần kiểm tra (MultipartFile hoặc List)
    private val fieldCache = ConcurrentHashMap<Class<*>, List<Field>>()

    //    @Around("within(@org.springframework.web.bind.annotation.RestController *)")
    fun validateFiles(joinPoint: ProceedingJoinPoint): Any? {

        val signature = joinPoint.signature as MethodSignature
        val method = signature.method
        val parameterAnnotations = method.parameterAnnotations
        joinPoint.args.forEachIndexed { index, arg ->
            val annotations = parameterAnnotations[index]
            val isAnnotated = annotations.any {
                it.annotationClass.java in listOf(
                    FileUploadConstraint::class.java,
                    FileUploadConstraintList::class.java
                )
            }

            if (isAnnotated) {
                return@forEachIndexed
            }
            validateObject(arg)
        }

        return joinPoint.proceed()
    }

    /**
     * Phương thức đệ quy để kiểm tra một đối tượng (obj) và các thuộc tính nested của nó.
     */
    private fun validateObject(obj: Any?) {
        // --- 1. KIỂM TRA ĐIỀU KIỆN DỪNG ĐỆ QUY (BASE CASES) ---
        // Bỏ qua nếu null hoặc là các kiểu dữ liệu cơ bản, chuỗi
        if (obj == null || obj is Number || obj is CharSequence || obj is Boolean) return

        // --- 2. XỬ LÝ TRƯỜNG HỢP LIST (MultipartFile hoặc List<DTO>) ---
        if (obj is List<*>) {
            // Lấy các MultipartFile trong List và validation nếu không dùng custom annotation
            val files = obj.filterIsInstance<MultipartFile>()
            if (files.isNotEmpty() && !files.first()::class.java.hasCustomValidationAnnotation()) {
                fileValidationService.validate(files)
            }

            // Tiếp tục đệ quy cho các phần tử trong List (xử lý nested DTO trong List)
            obj.forEach { item -> validateObject(item) }
            return
        }

        // --- 3. XỬ LÝ TRƯỜNG HỢP MULTIPARTFILE ĐƠN LẺ ---
        if (obj is MultipartFile) {
            // Validation file đơn lẻ nếu không dùng custom annotation
            if (!obj::class.java.hasCustomValidationAnnotation()) {
                fileValidationService.validate(obj)
            }
            return
        }

        // --- 4. XỬ LÝ DTO/NESTED OBJECT (RECURSIVE STEP) ---
        // Chỉ xử lý các đối tượng phức tạp thuộc package của bạn để tránh duyệt JDK/Spring classes
        if (obj::class.java.packageName.startsWith("vn.vietlife")) {

            // Lấy fields từ cache (hoặc tính toán và cache)
            val fieldsToValidate = fieldCache.computeIfAbsent(obj::class.java) { clazz ->
                getAllFields(clazz).filter {
                    // Chỉ cache các field thuộc loại MultipartFile hoặc List
                    it.type == MultipartFile::class.java || List::class.java.isAssignableFrom(it.type)
                }
            }

            fieldsToValidate.forEach { field ->
                field.isAccessible = true
                val value = field.get(obj) // Lấy giá trị của field bằng Reflection

                // Kiểm tra xem field có annotation custom hay không.
                val hasAnnotation = field.hasCustomValidationAnnotation()

                // Nếu KHÔNG có annotation custom, ta TỰ ĐỘNG validation
                if (!hasAnnotation) {
                    when (value) {
                        is MultipartFile -> {
                            fileValidationService.validate(value)
                        }

                        is List<*> -> {
                            val files = value.filterIsInstance<MultipartFile>()
                            if (files.isNotEmpty()) {
                                fileValidationService.validate(files)
                            }
                        }
                    }
                }

                // Gọi đệ quy cho giá trị của field (value).
                // Điều này xử lý cả Nested Object, List<DTO> và các List<MultipartFile> (để kiểm tra Nested DTO bên trong List)
                validateObject(value)
            }

        }
    }

    /**
     * Hàm phụ trợ để lấy tất cả các Field (bao gồm cả kế thừa) của một Class.
     */
    private fun getAllFields(clazz: Class<*>?): List<Field> {
        if (clazz == null || clazz == Any::class.java) return emptyList()

        val fields = mutableListOf<Field>()
        fields.addAll(clazz.declaredFields)
        // Đệ quy lấy fields từ lớp cha (Hỗ trợ Kế thừa)
        fields.addAll(getAllFields(clazz.superclass))
        return fields
    }

    /**
     * Hàm mở rộng cho Field để kiểm tra annotation custom (cho fields)
     */
    private fun Field.hasCustomValidationAnnotation(): Boolean {
        return this.annotations.any {
            it.annotationClass.java in listOf(FileUploadConstraintList::class.java, FileUploadConstraint::class.java)
        }
    }

    /**
     * Hàm mở rộng cho Class để kiểm tra annotation custom (cho tham số trực tiếp - ít khả thi hơn, nhưng để code clean)
     * *LƯU Ý: Validation thường dùng cho fields, không phải cho Class của tham số, nhưng giữ lại để bảo vệ.*
     */
    private fun Class<*>.hasCustomValidationAnnotation(): Boolean {
        // Trong trường hợp này, chúng ta giả định nếu MultipartFile là tham số trực tiếp,
        // nó sẽ không có Annotation. Annotation thường gắn với Field trong DTO.
        // Tuy nhiên, nếu bạn có logic khác, có thể mở rộng ở đây.
        return false
    }
}
