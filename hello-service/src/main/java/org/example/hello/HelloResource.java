package org.example.hello;

import io.opentelemetry.api.trace.Span;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.time.Instant;

@Path("/hello")
public class HelloResource {

    private static final Logger LOG = Logger.getLogger(HelloResource.class);

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String hello() throws InterruptedException {
        Span currentSpan = Span.current();
        String traceId = currentSpan.getSpanContext().getTraceId();
        String spanId = currentSpan.getSpanContext().getSpanId();

        LOG.infof("[HELLO-SERVICE] Request received - TraceId: %s, SpanId: %s", traceId, spanId);
        LOG.info("[HELLO-SERVICE] Starting 35 second delay...");

        Instant startTime = Instant.now();

        // Wait for 35 seconds before returning response
        Thread.sleep(Duration.ofSeconds(4).toMillis());

        Instant endTime = Instant.now();
        long elapsedSeconds = Duration.between(startTime, endTime).getSeconds();

        currentSpan = Span.current();
        traceId = currentSpan.getSpanContext().getTraceId();
        spanId = currentSpan.getSpanContext().getSpanId();

        LOG.infof("[HELLO-SERVICE] Delay completed after %d seconds - TraceId: %s", elapsedSeconds, traceId);
        LOG.infof("[HELLO-SERVICE] Sending response - TraceId: %s, SpanId: %s", traceId, spanId);

        return "Hello World! Response after 35 seconds";
    }
}
