package vn.vietlife.outpatientservice.business.import

import jakarta.validation.Validator
import org.springframework.context.annotation.Configuration

@Configuration
class ConfigImport(
    private val jakartaValidator: Validator,
) {

}