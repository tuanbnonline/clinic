package vn.vietlife.utils.number

import java.math.BigDecimal

object NumberToVietnameseCurrency {

    fun read(amount: BigDecimal?): String {
        // Kiểm tra null hoặc giá trị không hợp lệ
        if (amount == null || amount <= BigDecimal.ZERO) return "không đồng"

        // Chuyển BigDecimal thành Long, bỏ phần thập phân vì đây là tiền tệ VNĐ
        val numLong = try {
            amount.setScale(0, BigDecimal.ROUND_DOWN).toLong()
        } catch (e: ArithmeticException) {
            return "Invalid number format"
        }

        val units = arrayOf("", "nghìn", "triệu", "tỷ")
        val numText = arrayOf(
            "không", "một", "hai", "ba", "bốn", "năm",
            "sáu", "bảy", "tám", "chín"
        )

        fun readThreeDigits(number: Int): String {
            val hundreds = number / 100
            val tens = (number % 100) / 10
            val ones = number % 10

            val sb = StringBuilder()
            if (hundreds > 0) {
                sb.append("${numText[hundreds]} trăm")
                if (tens == 0 && ones > 0) sb.append(" linh")
            }
            if (tens > 1) {
                sb.append(" ${numText[tens]} mươi")
                if (ones == 1) sb.append(" mốt")
                else if (ones == 5) sb.append(" lăm")
                else if (ones > 0) sb.append(" ${numText[ones]}")
            } else if (tens == 1) {
                sb.append(" mười")
                if (ones == 1) sb.append(" một")
                else if (ones == 5) sb.append(" lăm")
                else if (ones > 0) sb.append(" ${numText[ones]}")
            } else if (tens == 0 && hundreds > 0 && ones > 0) {
                sb.append(" ${numText[ones]}")
            } else if (hundreds == 0 && tens == 0 && ones > 0) {
                sb.append(numText[ones])
            }
            return sb.toString().trim()
        }

        var num = numLong
        var unitIndex = 0
        val parts = mutableListOf<String>()

        while (num > 0) {
            val threeDigits = (num % 1000).toInt()
            if (threeDigits > 0) {
                val part = readThreeDigits(threeDigits)
                val unit = units[unitIndex]
                parts.add("$part ${if (unit.isNotEmpty()) unit else ""}".trim())
            }
            num /= 1000
            unitIndex++
            if (unitIndex >= units.size) unitIndex = 1
        }

        // Ghép các phần và viết hoa chữ cái đầu tiên
        return parts.reversed().joinToString(" ").replace("\\s+".toRegex(), " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() } + " đồng"
    }
}
