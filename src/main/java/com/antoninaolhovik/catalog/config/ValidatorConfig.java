package com.antoninaolhovik.catalog.config;

import com.antoninaolhovik.catalog.validation.BeanConstraintValidator;
import com.antoninaolhovik.catalog.validation.CompositeProductExportValidator;
import com.antoninaolhovik.catalog.validation.ExportDateRangeValidator;
import com.antoninaolhovik.catalog.validation.ProductExportValidator;
import com.antoninaolhovik.catalog.validation.SkuUniquenessWithinFileValidator;
import com.antoninaolhovik.catalog.validation.SpecialPricingValidator;

import org.hibernate.validator.HibernateValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;
import java.util.Locale;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

@Configuration
public class ValidatorConfig {

    @Bean
    public ValidatorFactory validatorFactory() {
        return Validation.byProvider(HibernateValidator.class)
                .configure()
                .defaultLocale(Locale.ENGLISH)
                .buildValidatorFactory();
    }

    @Bean
    public Validator validator(ValidatorFactory validatorFactory) {
        return validatorFactory.getValidator();
    }

    @Bean
    @Primary
    public ProductExportValidator compositeValidator(BeanConstraintValidator beanConstraintValidator,
                                                     ExportDateRangeValidator exportDateRangeValidator,
                                                     SkuUniquenessWithinFileValidator skuUniquenessValidator,
                                                     SpecialPricingValidator specialPricingValidator) {
        return new CompositeProductExportValidator(List.of(
                beanConstraintValidator,
                exportDateRangeValidator,
                skuUniquenessValidator,
                specialPricingValidator));
    }
}
