# Issue Reproduction Checklist

## Before Running

- [ ] Java 21 is installed: `java -version`
- [ ] Maven 3.8+ is installed: `mvn -version`
- [ ] Ports 8083 and 8084 are available

## Running the Reproduction

- [ ] Terminal 1: Started hello-service with `cd hello-service && mvn quarkus:dev`
- [ ] Terminal 2: Started caller-service with `cd caller-service && mvn quarkus:dev`
- [ ] Both services started successfully (check for "Listening on" message)

## Making the Test Request

- [ ] Executed: `curl http://localhost:8084/call-hello`
- [ ] Request took approximately 35+ seconds to complete
- [ ] Received response: "Caller Service received: Hello World! Response after 35 seconds"

## Observing TraceId Propagation

### In caller-service logs (Terminal 2):

- [ ] Log shows: `[CALLER-SERVICE] Request received - TraceId: [____________________], SpanId: [________]`
- [ ] Log shows: `[CALLER-SERVICE] Calling hello-service - TraceId: [____________________]`
- [ ] **Record the TraceId**: _______________________________________

### In hello-service logs (Terminal 1):

- [ ] Log shows: `[HELLO-SERVICE] Request received - TraceId: [____________________], SpanId: [________]`
- [ ] Log shows: `[HELLO-SERVICE] Starting 35 second delay...`
- [ ] After delay, log shows: `[HELLO-SERVICE] Delay completed after 35 seconds - TraceId: [____________________]`
- [ ] **Record the TraceId**: _______________________________________

## Verification

- [ ] **Are both TraceIds IDENTICAL?** YES / NO
- [ ] **Did the request complete without errors?** YES / NO
- [ ] **Did both services maintain the same TraceId throughout?** YES / NO

## Issue Reproduction Result

If the TraceIds are **DIFFERENT** or **NOT PROPAGATED**, the issue is reproduced.

**Expected:** Both services show the same TraceId  
**Actual:** (Describe what you observed)

___________________________________________________________________________

___________________________________________________________________________

## Additional Observations

(Note any error messages, warnings, or unexpected behavior)

___________________________________________________________________________

___________________________________________________________________________

___________________________________________________________________________

## Environment Information

- **Java Version**: _______________
- **Maven Version**: _______________
- **Operating System**: _______________
- **Quarkus Version**: 3.27.1 (from pom.xml)
- **Date Tested**: _______________

## Next Steps

1. If issue is reproduced, document findings in: https://github.com/quarkusio/quarkus/issues/52239
2. Try different propagator configurations by setting environment variables:
   - `export OTEL_PROPAGATION=tracecontext` (or `b3`, `b3multi`, `jaeger`, etc.)
3. Compare results with different timeout values

---

For more information, see [README.md](README.md) and [CONTRIBUTING.md](CONTRIBUTING.md)
