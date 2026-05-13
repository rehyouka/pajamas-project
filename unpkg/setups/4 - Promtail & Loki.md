# Workflow

```
Spring Boot (stdout/file)
        ↓
Kubernetes Pod 日志
        ↓
Promtail (DaemonSet)
        ↓
Loki
        ↓
Grafana
```

# Installation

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

### Promtail

```shell
helm upgrade --install promtail grafana/promtail -n monitoring -f ../scripts/promtail_user_values.yaml
```

[promtail_user_values.yaml](..%2Fscripts%2Fpromtail_user_values.yaml)

### Loki

```shell
helm upgrade --install loki grafana/loki -n monitoring -f ../scripts/loki_user_values.yaml
```

[loki_user_values.yaml](..%2Fscripts%2Floki_user_values.yaml)

# validation

```shell
kubectl get pods -n monitoring -w
```

```shell
kubectl get svc -n monitoring
```

```shell
kubectl get pvc -n monitoring -l app.kubernetes.io/name=loki
```