package com.quizmindai.evaluation.config;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.quizmindai.evaluation.repository")
@EntityScan(basePackages = "com.quizmindai.evaluation.entity")
public class EvaluationJpaConfig {
}
