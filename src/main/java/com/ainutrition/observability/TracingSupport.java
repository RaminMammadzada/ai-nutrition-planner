package com.ainutrition.observability;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;

import java.util.List;
import java.util.function.Supplier;

public class TracingSupport {

    private final Tracer tracer = GlobalOpenTelemetry.getTracer("ai-nutrition-planner");

    public <T> T traceAgentPath(String agentPath, Supplier<T> operation) {
        Span span = tracer.spanBuilder("agent.path")
                .setSpanKind(SpanKind.INTERNAL)
                .startSpan();
        try {
            span.setAttribute("agent_path", agentPath);
            T result = operation.get();
            span.setStatus(StatusCode.OK);
            return result;
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(StatusCode.ERROR);
            throw e;
        } finally {
            span.end();
        }
    }

    public <T> T traceToolLatency(String toolName, Supplier<T> operation) {
        long start = System.currentTimeMillis();
        Span span = tracer.spanBuilder("tool.call").startSpan();
        try {
            T result = operation.get();
            span.setAttribute("tool_name", toolName);
            span.setAttribute("tool_latency", System.currentTimeMillis() - start);
            return result;
        } finally {
            span.end();
        }
    }

    public void traceSafetyFlags(List<String> flags) {
        Span span = tracer.spanBuilder("safety.flags").startSpan();
        try {
            span.setAttribute("safety_flags", String.join(",", flags));
        } finally {
            span.end();
        }
    }
}
