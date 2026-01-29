# Quick Start Guide

## Reproduce Quarkus Issue #52239

### 1. Start Services (2 terminals required)

**Terminal 1:**
```bash
cd hello-service
mvn quarkus:dev
```

**Terminal 2:**
```bash
cd caller-service
mvn quarkus:dev
```

### 2. Make Test Request

```bash
curl http://localhost:8084/call-hello
```

### 3. Observe TraceId in Logs

**Check Terminal 1 (hello-service):**
```
[HELLO-SERVICE] Request received - TraceId: xxxxxxxxxxxxxxxx, SpanId: xxxxxxxx
```

**Check Terminal 2 (caller-service):**
```
[CALLER-SERVICE] Request received - TraceId: xxxxxxxxxxxxxxxx, SpanId: xxxxxxxx
[CALLER-SERVICE] Calling hello-service - TraceId: xxxxxxxxxxxxxxxx
```

**Expected:** Both services show the SAME TraceId  
**Issue:** Verify if TraceId is properly propagated in long-running requests (35+ seconds)

---

### Cleanup Build Artifacts

To remove all build artifacts and start fresh:

**Windows:**
```cmd
cleanup.bat
```

**Linux/Mac:**
```bash
mvn clean
```

---

📖 See [README.md](README.md) for full documentation  
🔗 Related: [Quarkus Issue #52239](https://github.com/quarkusio/quarkus/issues/52239)
