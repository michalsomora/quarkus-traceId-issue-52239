package org.example.caller;

import io.opentelemetry.api.trace.Span;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.example.caller.client.HelloServiceClient;
import org.jboss.logging.Logger;

@Path("/call-hello")
public class CallerResource {

    private static final Logger LOG = Logger.getLogger(CallerResource.class);

    @Inject
    @RestClient
    HelloServiceClient helloServiceClient;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String callHello() {
        Span currentSpan = Span.current();
        String traceId = currentSpan.getSpanContext().getTraceId();
        String spanId = currentSpan.getSpanContext().getSpanId();

        LOG.infof("[CALLER-SERVICE] Request received - TraceId: %s, SpanId: %s", traceId, spanId);
        LOG.infof("[CALLER-SERVICE] Calling hello-service - TraceId: %s", traceId);

        String response;
        try {
            response = helloServiceClient.hello();
            LOG.infof("[CALLER-SERVICE] Received response from hello-service - TraceId: %s", traceId);
            LOG.infof("[CALLER-SERVICE] Response: %s", response);
        } catch (Exception e) {
            LOG.errorf(e, "[CALLER-SERVICE] Error calling hello-service - TraceId: %s", traceId);
            throw e;
        }

        LOG.infof("[CALLER-SERVICE] Sending response to client - TraceId: %s, SpanId: %s", traceId, spanId);
        return "Caller Service received: " + response;
    }
}
