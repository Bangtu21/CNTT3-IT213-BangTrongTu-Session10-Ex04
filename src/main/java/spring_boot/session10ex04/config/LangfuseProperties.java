package spring_boot.session10ex04.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "langfuse")
public record LangfuseProperties(
        String host,
        String publicKey,
        String secretKey
) {
}