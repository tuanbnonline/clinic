package vn.vietlife.core

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ErrorCode(
    val errorCode: String
)
