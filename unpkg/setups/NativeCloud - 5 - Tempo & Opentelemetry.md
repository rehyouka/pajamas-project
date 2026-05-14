# workflow

```
[ Applcation Code ]
      ↓
Micrometer Tracing（genrerate trace）
      ↓
OpenTelemetry Bridge（export trace）
      ↓
Tempo / Jaeger（store trace）

Same time:

Logback + logstash encoder（Output logs in JSON format）
      ↓
Loki / Filesystem / ELK
```

# Tempo

### Installation

```shell
helm upgrade --install tempo grafana/tempo -n monitoring
```

### Validation

```shell
kubectl get pods -n monitoring | findstr tempo
```

```shell
kubectl get svc -n monitoring | findstr tempo
```

# OpenTelemetry

### Installation

```shell
helm repo list
```

```shell
helm repo add open-telemetry https://open-telemetry.github.io/opentelemetry-helm-charts
```

```shell
helm repo update
```

```shell
helm repo list
```

```shell
helm upgrade --install otel-collector open-telemetry/opentelemetry-collector -n monitoring --values -f ../scripts/opentelemetry_user_values.yaml
```

[opentelemetry_user_values.yaml](..%2Fscripts%2Fopentelemetry_user_values.yaml)

### Validation

```shell
kubectl get pods -n monitoring | findstr otel
```

```shell
kubectl get svc -n monitoring | findstr otel
```