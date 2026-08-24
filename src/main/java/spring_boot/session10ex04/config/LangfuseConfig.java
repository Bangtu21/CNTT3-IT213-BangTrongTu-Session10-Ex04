package spring_boot.session10ex04.config;

import com.langfuse.client.LangfuseClient;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(LangfuseProperties.class)
public class LangfuseConfig {

    @Value("${otel.exporter.otlp.endpoint}")
    private String otelEndpoint;

    @Value("${spring.application.name}")
    private String serviceName;

    @Bean
    public LangfuseClient langfuseClient(
            LangfuseProperties properties
    ) {

        return LangfuseClient.builder()
                .url(properties.host())
                .credentials(
                        properties.publicKey(),
                        properties.secretKey()
                )
                .build();
    }

    @Bean
    public OpenTelemetry openTelemetry(
            LangfuseProperties properties
    ) {

        String auth =
                properties.publicKey()
                        + ":"
                        + properties.secretKey();

        String basicAuth =
                Base64.getEncoder()
                        .encodeToString(
                                auth.getBytes(
                                        StandardCharsets.UTF_8
                                )
                        );

        OtlpHttpSpanExporter exporter =
                OtlpHttpSpanExporter.builder()
                        .setEndpoint(
                                otelEndpoint + "/v1/traces"
                        )
                        .addHeader(
                                "Authorization",
                                "Basic " + basicAuth
                        )
                        .addHeader(
                                "x-langfuse-ingestion-version",
                                "4"
                        )
                        .build();

        SdkTracerProvider tracerProvider =
                SdkTracerProvider.builder()
                        .setResource(
                                Resource.getDefault()
                                        .toBuilder()
                                        .put(
                                                "service.name",
                                                serviceName
                                        )
                                        .build()
                        )
                        .addSpanProcessor(
                                BatchSpanProcessor.builder(exporter)
                                        .build()
                        )
                        .build();

        return OpenTelemetrySdk.builder()
                .setTracerProvider(tracerProvider)
                .build();
    }

    @Bean
    public Tracer langfuseTracer(
            OpenTelemetry openTelemetry
    ) {

        return openTelemetry.getTracer(
                "spring_boot.session10ex04",
                "1.0.0"
        );
    }
}
