package vn.vietlife.adminservice.validators

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import vn.vietlife.adminservice.business.category.entity.MedicineInteraction

class MedicineInteractionValidator : ConstraintValidator<MedicineInteractionConstraint, MedicineInteraction?> {
    override fun isValid(p0: MedicineInteraction?, p1: ConstraintValidatorContext?): Boolean {
        return if (p0 == null) {
            true
        } else {
            if (p0.index == MedicineInteraction.Index.MEDICINE_INTERACTION) {
                return p0.itemId != null
            }
            false
        }
    }
}