package vn.vietlife.utils.mapper

import vn.vietlife.utils.DateFormatUtil
import vn.vietlife.utils.NumberFormatUtil
import java.lang.reflect.Field
import java.math.BigDecimal
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap

class AnnotationExportMapper<T : Any>(
    private val clazz: Class<T>
) {

    companion object {
        private val fieldCache = ConcurrentHashMap<Class<*>, Array<Field>>()
    }

    fun map(index: Int, rs: ResultSet): T {
        val instance = clazz.getDeclaredConstructor().newInstance()

        val fields = fieldCache.computeIfAbsent(clazz) {
            clazz.declaredFields.also { arr ->
                arr.forEach { it.isAccessible = true }
            }
        }

        for (field in fields) {

            // get column name
            val columnAnno = field.getAnnotation(ExcelColumn::class.java)
            val columnName = columnAnno?.name ?: field.name

            val rawValue = runCatching { rs.getObject(columnName) }.getOrNull()

            val convertedValue = convertValue(field, rawValue)

            val finalValue = processAnnotations(field, convertedValue)

            if (field.name == "index") {
                field.set(instance, index)
            } else {
                field.set(instance, finalValue)
            }
        }

        return instance
    }

    private fun processAnnotations(field: Field, value: Any?): Any? {

        // ===== FORMAT DATE =====
        field.getAnnotation(FormatDate::class.java)?.let { anno ->

            val timestamp = when (value) {
                is Timestamp -> value
                is java.sql.Date -> Timestamp(value.time)
                is LocalDateTime -> Timestamp.valueOf(value)
                is LocalDate -> Timestamp.valueOf(value.atStartOfDay())
                else -> null
            }

            return DateFormatUtil.formatDateTimeString(timestamp, anno.pattern)
        }

        // ===== FORMAT NUMBER =====
        if (field.isAnnotationPresent(FormatNumber::class.java)) {
            return NumberFormatUtil.formatNumber(value as? BigDecimal)
        }

        // ===== BOOLEAN LABEL =====
        field.getAnnotation(BooleanLabel::class.java)?.let {
            val v = when (value) {
                is Boolean -> value
                is Number -> value.toInt() != 0
                else -> false
            }
            return if (v) it.trueLabel else it.falseLabel
        }

        // ===== ENUM LABEL AUTO =====
        field.getAnnotation(EnumLabel::class.java)?.let { anno ->

            if (field.type.isEnum) {
                return value
            }

            val enumValue = when (value) {

                is Number -> {
                    anno.enumClass.java.enumConstants
                        .getOrNull(value.toInt())
                }

                else -> {
                    val name = value?.toString()
                        ?.trim()
                        ?.uppercase()
                        ?.replace("-", "_")
                        ?.replace(" ", "_")

                    runCatching {
                        java.lang.Enum.valueOf(anno.enumClass.java, name)
                    }.getOrNull()
                }
            } ?: return ""

            if (anno.auto) {
                return (enumValue as? HasLabel)?.label() ?: enumValue.name
            }

            return enumValue.name
        }

        return value
    }

    private fun convertValue(field: Field, value: Any?): Any? {

        if (value == null) return null

        return when {

            // ===== ENUM =====
            field.type.isEnum -> {
                val enumClass = field.type as Class<out Enum<*>>

                val name = value.toString()
                    .trim()
                    .uppercase()
                    .replace("-", "_")
                    .replace(" ", "_")

                runCatching {
                    java.lang.Enum.valueOf(enumClass, name)
                }.getOrNull()
            }

            // ===== Timestamp → LocalDateTime =====
            field.type == LocalDateTime::class.java && value is Timestamp ->
                value.toLocalDateTime()

            // ===== Date → LocalDate =====
            field.type == LocalDate::class.java && value is java.sql.Date ->
                value.toLocalDate()

            // ===== BigDecimal → Double ===== (optional)
            field.type == Double::class.java && value is BigDecimal ->
                value.toDouble()

            // ===== BigDecimal → Int ===== (optional)
            field.type == Int::class.java && value is BigDecimal ->
                value.toInt()

            else -> value
        }
    }
}