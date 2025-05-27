package vn.vietlife.utils.exception

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ErrorCode(
    val errorCode: String
)
