package vn.vietlife.utils.mapper

import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD)
annotation class ExcelColumn(val name: String)

@Target(AnnotationTarget.FIELD)
annotation class FormatNumber

@Target(AnnotationTarget.FIELD)
annotation class BooleanLabel(
    val trueLabel: String = "Yes",
    val falseLabel: String = "No",
    val nullLabel: String = ""
)

@Target(AnnotationTarget.FIELD)
annotation class EnumLabel(
    val enumClass: KClass<out Enum<*>>,
    val auto: Boolean = false
)

@Target(AnnotationTarget.FIELD)
annotation class FormatDate(
    val pattern: String = "dd/MM/yyyy"
)