package vn.vietlife.utils.abac

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class AbacAttribute(
    val name: String = "",
    val description: String = ""
)
