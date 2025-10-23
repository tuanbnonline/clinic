package vn.vietlife.sercurity

enum class Action {
    VIEW, ADD, EDIT, DELETE, CONFIG
}

enum class DataSource {
    CACHE, DATABASE
}


@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Permission(val dataSource: DataSource = DataSource.CACHE, vararg val actions: Action)