package vn.vietlife.utils.mapper

import org.modelmapper.ModelMapper
import org.modelmapper.convention.MatchingStrategies
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ModelMapperConfig {
    @Bean
    fun modelMapper(): ModelMapper {
        val modelMapper = ModelMapper()
        modelMapper.configuration.apply {
            this.matchingStrategy = MatchingStrategies.STRICT
            this.isFieldMatchingEnabled = true
            this.isAmbiguityIgnored = true
        }
        return modelMapper
    }

    @Bean("modelMapperSkipNull")
    fun modelMapperSkipNull(): ModelMapper {
        val modelMapper = ModelMapper()
        modelMapper.configuration.apply {
            this.matchingStrategy = MatchingStrategies.STRICT
//            this.isFieldMatchingEnabled = true
            this.isSkipNullEnabled = true
            this.isAmbiguityIgnored = true
        }
        return modelMapper
    }

}