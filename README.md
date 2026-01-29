# Quarkus Issue #52239 - TraceId Not Propagated Reproduction

This repository reproduces the issue described in [Quarkus Issue #52239](https://github.com/quarkusio/quarkus/issues/52239#issuecomment-3812022584) where the TraceId is not properly propagated between microservices when using OpenTelemetry.

## Issue Description

When making a REST call from one Quarkus service to another with OpenTelemetry enabled, the TraceId should be automatically propagated via HTTP headers (W3C Trace Context). However, this reproduction project tests scenarios with **long-running requests (35+ seconds)** to verify if:

1. The TraceId is correctly propagated from the caller service to the downstream service
2. The trace context remains intact throughout the entire request lifecycle
3. Both services log the same TraceId for correlated distributed tracing

**Expected Behavior:** Both services should share the same TraceId for a single request chain.

**Issue to Verify:** Check if TraceId propagation works correctly in long-running HTTP requests.

## Project Structure

This project contains two Quarkus 3.27.1 microservices:

1. **hello-service** (Port 8083) - A service with a `/hello` endpoint that delays response for 35 seconds
2. **caller-service** (Port 8084) - A service that calls the hello-service and demonstrates the TraceId propagation issue

## Prerequisites

- Java 21
- Maven 3.8+

## Running the Reproduction

### Step 1: Start hello-service

Open a terminal and start the hello-service:

```bash
cd hello-service
mvn quarkus:dev
```

Wait for the service to start. You should see:
```
INFO  [io.quarkus] hello-service 1.0-SNAPSHOT on JVM started in X.XXXs. Listening on: http://localhost:8083
```

### Step 2: Start caller-service

Open a second terminal and start the caller-service:

```bash
cd caller-service
mvn quarkus:dev
```

Wait for the service to start. You should see:
```
INFO  [io.quarkus] caller-service 1.0-SNAPSHOT on JVM started in X.XXXs. Listening on: http://localhost:8084
```

### Step 3: Reproduce the Issue

Make a request to the caller-service:

```bash
curl http://localhost:8084/call-hello
```

### Step 4: Observe the TraceId

**What to Look For:**

1. **In caller-service logs (Terminal 2)**, you should see:
   ```
   [CALLER-SERVICE] Request received - TraceId: 1234567890abcdef1234567890abcdef, SpanId: abcdef1234567890
   [CALLER-SERVICE] Calling hello-service - TraceId: 1234567890abcdef1234567890abcdef
   ```

2. **In hello-service logs (Terminal 1)**, you should see:
   ```
   [HELLO-SERVICE] Request received - TraceId: 1234567890abcdef1234567890abcdef, SpanId: fedcba0987654321
   [HELLO-SERVICE] Starting 35 second delay...
   [HELLO-SERVICE] Delay completed after 35 seconds - TraceId: 1234567890abcdef1234567890abcdef
   [HELLO-SERVICE] Sending response - TraceId: 1234567890abcdef1234567890abcdef, SpanId: fedcba0987654321
   ```

3. **Then back in caller-service logs:**
   ```
   [CALLER-SERVICE] Received response from hello-service - TraceId: 1234567890abcdef1234567890abcdef
   [CALLER-SERVICE] Sending response to client - TraceId: 1234567890abcdef1234567890abcdef, SpanId: abcdef1234567890
   ```

**Expected Behavior:**
- ✅ The caller-service console should show a TraceId
- ✅ The hello-service console should show the **same TraceId**
- ✅ Both services should share the same trace context throughout the 35-second request
- ✅ SpanIds will be different (each service has its own span) but TraceId should be identical

**Issue to Verify:**
- ❌ Are the TraceIds different between the two services?
- ❌ Is the TraceId lost or regenerated in the downstream service?
- ❌ Does the trace context break during the long-running request?

## Testing Endpoints

### Direct hello-service call:
```bash
curl http://localhost:8083/hello
```
Response after 35 seconds: `"Hello World! Response after 35 seconds"`

### Call through caller-service (reproduces the issue):
```bash
curl http://localhost:8084/call-hello
```
Response after 35+ seconds: `"Caller Service received: Hello World! Response after 35 seconds"`

## Configuration Details

### OpenTelemetry Settings (Both Services)
- **Quarkus Version**: 3.27.1
- **Traces**: Enabled with logging exporter
- **Metrics**: Disabled
- **Logs**: Enabled

### Service-Specific Configuration

**hello-service:**
- Port: 8083
- Service name: `hello-service`
- Endpoint: `GET /hello`
- Response delay: 35 seconds

**caller-service:**
- Port: 8084
- Service name: `caller-service`
- Endpoint: `GET /call-hello`
- REST client timeout: 60 seconds
- Target: `http://localhost:8083/hello`

## Log Prefixes

To easily identify which service is logging:
- **hello-service logs**: `[HELLO-SERVICE]`
- **caller-service logs**: `[CALLER-SERVICE]`

## Building for Production

To build both services:

```bash
mvn clean package
```

To run the packaged applications:

```bash
# Terminal 1
java -jar hello-service/target/quarkus-app/quarkus-run.jar

# Terminal 2
java -jar caller-service/target/quarkus-app/quarkus-run.jar
```

## Additional Resources

- **[QUICKSTART.md](QUICKSTART.md)** - Quick reference for running the reproduction
- **[REPRODUCTION-CHECKLIST.md](REPRODUCTION-CHECKLIST.md)** - Detailed checklist for documenting your findings
- **[PROJECT-STRUCTURE.md](PROJECT-STRUCTURE.md)** - Overview of the project structure
- **[CONTRIBUTING.md](CONTRIBUTING.md)** - How to report your findings

## Related Issue

See [Quarkus Issue #52239](https://github.com/quarkusio/quarkus/issues/52239#issuecomment-3812022584) for more details about this TraceId propagation issue.



