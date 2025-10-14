package vn.vietlife.sercurity

enum class Action {
    VIEW, ADD, EDIT, DELETE
}

enum class DataSource {
    CACHE, DB
}


@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Permission(val dataSource: DataSource, vararg val actions: Action)