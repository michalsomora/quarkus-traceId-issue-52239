# Project Structure - Quarkus Issue #52239 Reproduction

## Overview
This is a multi-module Maven project designed to reproduce [Quarkus Issue #52239](https://github.com/quarkusio/quarkus/issues/52239) - TraceId propagation issues with OpenTelemetry in long-running requests.

## Directory Structure

```
quarkus-traceId-issue-52239/
├── pom.xml                          # Parent POM (multi-module)
├── README.md                        # Issue reproduction guide
├── PROJECT-STRUCTURE.md             # This file
├── start-guide.bat                  # Windows helper script
│
├── hello-service/                   # Service 1: Simulates long-running endpoint
│   ├── pom.xml                      # Hello service dependencies
│   └── src/main/
│       ├── java/org/example/hello/
│       │   └── HelloResource.java   # REST endpoint with 35s delay
│       └── resources/
│           └── application.properties # Port 8083, OpenTelemetry config
│
└── caller-service/                  # Service 2: Calls hello-service
    ├── pom.xml                      # Caller service dependencies (includes REST client)
    └── src/main/
        ├── java/org/example/caller/
        │   ├── CallerResource.java  # REST endpoint that calls hello-service
        │   └── client/
        │       └── HelloServiceClient.java # REST client interface
        └── resources/
            └── application.properties # Port 8084, REST client config, OpenTelemetry
```

## Purpose of Each Component

### hello-service
**Purpose**: Simulates a backend service with a long-running operation (35 seconds)

- **Port**: 8083
- **Endpoint**: `GET /hello`
- **Behavior**: 
  - Logs incoming request with TraceId and SpanId
  - Sleeps for 35 seconds
  - Logs completion with TraceId
  - Returns response
- **Key Feature**: Tests if TraceId is properly received from upstream services

### caller-service
**Purpose**: Acts as an API gateway or intermediary service that calls hello-service

- **Port**: 8084
- **Endpoint**: `GET /call-hello`
- **Behavior**:
  - Logs incoming request with TraceId
  - Makes HTTP call to hello-service using Quarkus REST Client
  - Logs response from hello-service
  - Returns combined response
- **Key Feature**: Tests if TraceId is properly propagated to downstream services
- **Timeout**: 60 seconds to accommodate the 35-second delay

## Issue Reproduction Scenario

The issue being reproduced:
1. Client makes request to `caller-service` (generates TraceId)
2. `caller-service` calls `hello-service` with REST Client
3. **Issue**: Check if the TraceId is properly propagated from caller-service to hello-service
4. Both services should show the same TraceId in their logs

## Key Configuration

### OpenTelemetry Settings (Both Services)
- **Version**: Quarkus 3.27.1
- **Traces**: Enabled with logging exporter
- **Metrics**: Disabled (to reduce noise)
- **Propagation**: Automatic via Quarkus OpenTelemetry extension

### REST Client Configuration (caller-service)
```properties
quarkus.rest-client.hello-service.url=http://localhost:8083
quarkus.rest-client.hello-service.read-timeout=60000
quarkus.rest-client.hello-service.connect-timeout=5000
```

## Dependencies

Both services include:
- `quarkus-rest` - REST endpoints
- `quarkus-opentelemetry` - OpenTelemetry support
- `opentelemetry-exporter-logging` - Console trace export
- `quarkus-arc` - Dependency injection

Caller-service additionally includes:
- `quarkus-rest-client-jackson` - REST client with trace propagation

## Running the Reproduction

See [README.md](README.md) for detailed instructions on how to run and observe the issue.

## Expected vs Actual Behavior

**Expected**: 
- Both services log the same TraceId for a single request chain
- Trace context is automatically propagated via HTTP headers

**Actual** (Issue):
- Observe the console logs to see if TraceId propagation works correctly
- Check if there are any anomalies with long-running requests (35+ seconds)

