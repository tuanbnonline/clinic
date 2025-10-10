package vn.vietlife.core.sercurity

enum class Action {
    VIEW, ADD, EDIT, DELETE
}

enum class Source {
    CACHE, DB
}


@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Permission(val source: Source, vararg val actions: Action)