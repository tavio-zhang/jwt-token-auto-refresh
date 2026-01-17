package com.demo.jwt.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "security.whitelist")
public class WhiteListProperties {

    private List<String> authList;

    private List<String> swaggerList;
}
