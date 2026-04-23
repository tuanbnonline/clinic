package vn.vietlife.utils.string

class StringFormat {
    companion object {
        fun addWildcards(input: String?, lowercase: Boolean = true): String {
            return if (input.isNullOrBlank()) {
                "%"
            } else {
                val output = if (lowercase) input.trim().lowercase() else input.trim()
                "%$output%"
            }
        }

        fun camelToUpperSnake(input: String): String =
            input.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").uppercase()

        fun camelToSnake(input: String): String =
            input.replace(Regex("([a-z0-9])([A-Z])"), "$1_$2").lowercase()

        fun snakeToCamel(input: String): String {
            val parts = input.split("_")
            if (parts.isEmpty()) return input
            return parts.first() + parts.drop(1).joinToString("") {
                it.replaceFirstChar { c -> c.uppercase() }
            }
        }

    }
}