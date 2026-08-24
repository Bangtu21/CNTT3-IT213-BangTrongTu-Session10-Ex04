package spring_boot.session10ex04.service;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.Tracer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LlmUsageService {
    private final Tracer tracer;
    public String callCustomModel(
            String model,
            String input,
            String output,
            int inputTokens,
            int outputTokens
    ) {

        Span span = tracer
                .spanBuilder("custom-llm-generation")
                .setSpanKind(SpanKind.INTERNAL)
                .startSpan();
        try {
            int totalTokens = inputTokens + outputTokens;
            span.setAttribute("gen_ai.system", "custom");
            span.setAttribute("gen_ai.request.model", model);
            span.setAttribute("gen_ai.usage.input_tokens", inputTokens);
            span.setAttribute("gen_ai.usage.output_tokens", outputTokens);
            span.setAttribute("gen_ai.usage.total_tokens", totalTokens);
            span.setAttribute("gen_ai.prompt", input);
            span.setAttribute("gen_ai.completion", output);
            return output;
        } finally {
            span.end();
        }
    }
}
