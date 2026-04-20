package vn.vietlife.core.config.enum

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class PostgresEnum(val typeName: String)