package vn.vietlife.utils.validator.commons

class PasswordValidator {
    companion object {
        fun validatePassword(
            password: String,
            minLength: Int = 8,
            maxLength: Int = 64,
            allowSpecialCharacters: String = "@#$%^&+=!?.*_-"
        ): List<String> {
            val errors = mutableListOf<String>()

            if (password.length < minLength) errors += "Mật khẩu phải có ít nhất $minLength ký tự"
            if (password.length > maxLength) errors += "Mật khẩu phải ít hơn $maxLength ký tự"
            if (!password.any { it.isLowerCase() }) errors += "Mật khẩu phải chứa ít nhất 1 chữ thường"
            if (!password.any { it.isUpperCase() }) errors += "Mật khẩu phải chứa ít nhất 1 chữ hoa"
            if (!password.any { it.isDigit() }) errors += "Mật khẩu phải chứa ít nhất 1 chữ số"
            if (!password.any { allowSpecialCharacters.contains(it) }) errors += "Mật khẩu  phải chứa ít nhất 1 ký tự đặc biệt $allowSpecialCharacters"

            if (!password.all { it.isLetterOrDigit() || allowSpecialCharacters.contains(it) }) {
                errors += "Chỉ được phép chứa chữ, số và ký tự đặc biệt $allowSpecialCharacters"
            }

            return errors
        }
    }
}