package vn.vietlife.utils.mapper

import kotlin.reflect.full.memberProperties

inline fun <reified T : Any> T.toMap(): Map<String, Any?> {
    return T::class.memberProperties.associate { prop ->
        val key = prop.name
            .replace(Regex("([a-z])([A-Z])"), "$1_$2") // camelCase -> snake_case
            .uppercase() // uppercase
        key to prop.get(this)
    }
}
