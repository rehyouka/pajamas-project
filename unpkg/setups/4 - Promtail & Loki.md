# Workflow

```
Spring Boot (stdout/file)
        ↓
Kubernetes Pod Log
        ↓
Promtail (DaemonSet)
        ↓
Loki
        ↓
Grafana
```

# Promtail

### Installation

```shell
helm repo list
```

```shell
helm repo add grafana https://grafana.github.io/helm-charts
```

```shell
helm repo update
```

```shell
helm repo list
```

```shell
helm upgrade --install promtail grafana/promtail -n monitoring -f ../scripts/promtail_user_values.yaml
```

[promtail_user_values.yaml](..%2Fscripts%2Fpromtail_user_values.yaml)

### Validation

```shell
kubectl get pods -n monitoring | findstr promtail
```

# Loki

### Validation

```shell
helm upgrade --install loki grafana/loki -n monitoring -f ../scripts/loki_user_values.yaml
```

[loki_user_values.yaml](..%2Fscripts%2Floki_user_values.yaml)

### validation

```shell
kubectl get pods -n monitoring | findstr loki
```

```shell
kubectl get svc -n monitoring | findstr loki
```

PersistentVolumeClaim

```shell
kubectl get pvc -n monitoring -l app.kubernetes.io/name=loki
```

```shell
# expected >>> ready
curl.exe -s http://127.0.0.1:3100/ready ; Start-Sleep -Seconds 2
```