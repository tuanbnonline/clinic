package vn.vietlife.core.config

enum class Action {
    VIEW, ADD, EDIT, DELETE, CONFIG, EXPORT,
    PRINT,
    APPROVE,
    CONFIRM,
    CANCEL,
    FINISH
}

enum class DataSource {
    CACHE, DATABASE
}


//CLASS -> default strict =true
//Method -> default =false
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Permission(
    vararg val actions: Action,
    val dataSource: DataSource = DataSource.CACHE,
    val strict: Boolean = false //Check nghiem ngat: permission EDIT ->user chi co duy nhat EDIT
    //strict =false -> exist User: VIEW,EDIT bao gom  permission EDIT
)