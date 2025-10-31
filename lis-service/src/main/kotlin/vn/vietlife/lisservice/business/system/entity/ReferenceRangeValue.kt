package vn.vietlife.lisservice.business.system.entity

import vn.vietlife.core.constant.lis.LisAbnormalFlag
import vn.vietlife.utils.exception.ValidationException


class ReferenceRangeValue(
    val minInclusive: Boolean = true, // Mặc định là bao gồm cận dưới (>=)
    val maxInclusive: Boolean = true, // Mặc định là bao gồm cận trên (<=)
    val minValue: Float? = null, // Giá trị cận dưới (có thể null nếu không có cận dưới)
    val maxValue: Float? = null  // Giá trị cận trên (có thể null nếu không có cận trên)
) {
    init {
        require(minValue != null || maxValue != null) {
            throw ValidationException(
                "ReferenceRangeValue.minValue.invalid",
                "reference range value must have at least one bound (min or max)\""
            )
        }

        require(minValue == null || maxValue == null || minValue < maxValue) {
            throw ValidationException(
                "ReferenceRangeValue.minValue.invalid",
                "minValue must be less than maxValue when both are not null"
            )
        }
    }

    fun getFlag(value: Float): LisAbnormalFlag {
        // Kiểm tra xem giá trị có thấp hơn cận dưới hay không
        // Nếu minValue là null, coi như không có cận dưới, nên không thể "thấp hơn"
        val isBelowMin = when {
            minValue == null -> false
            minInclusive -> value < minValue // Nếu >= min, thì < min là thấp
            else -> value <= minValue       // Nếu > min, thì <= min là thấp (hoặc bằng ngưỡng nhưng không được tính trong khoảng)
        }

        // Kiểm tra xem giá trị có cao hơn cận trên hay không
        // Nếu maxValue là null, coi như không có cận trên, nên không thể "cao hơn"
        val isAboveMax = when {
            maxValue == null -> false
            maxInclusive -> value > maxValue // Nếu <= max, thì > max là cao
            else -> value >= maxValue       // Nếu < max, thì >= max là cao (hoặc bằng ngưỡng nhưng không được tính trong khoảng)
        }

        return when {
            isBelowMin -> LisAbnormalFlag.LOW
            isAboveMax -> LisAbnormalFlag.HIGH
            else -> LisAbnormalFlag.NORMAL // Nếu không thấp hơn min và không cao hơn max, thì là bình thường
        }
    }

    override fun toString(): String {
        return when {
            minValue != null && maxValue != null -> "$minValue - $maxValue"
            minValue != null -> if (minInclusive) "&le; $minValue" else "&lt; $minValue"
            maxValue != null -> if (maxInclusive) "&ge; $maxValue" else "&lt; $maxValue"
            else -> ""
        }
    }
}
