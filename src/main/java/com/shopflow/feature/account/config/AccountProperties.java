package com.shopflow.feature.account.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;

import org.springframework.stereotype.Component;

@Data
@Valid
@Component
@ConfigurationProperties(prefix = "app.account")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AccountProperties {
    @Min(0)
    @Max(900)
    int ttlLogin;
}
