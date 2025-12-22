package vn.vietlife.sercurity.resource

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ResourceDef(
    val code: String,
    val name: String
)