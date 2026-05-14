# Installation

```shell
helm repo list
```

```shell
helm repo add prometheus-community https://helm-charts.itboon.top/prometheus-community
```

```shell
helm repo update
```

```shell
helm repo list
```

```shell
helm upgrade --install kube-prometheus-stack prometheus-community/kube-prometheus-stack -n monitoring --create-namespace -f ../scripts/kube_prometheus_stack_user_values.yaml
```

[kube_prometheus_stack_user_values.yaml(hard code username & passowrd of Grafana)](..%2Fscripts%2Fkube_prometheus_stack_user_values.yaml)

# Validation

```shell
kubectl get pods -n monitoring -w
```

servicemonitor install automatically as a Custom-Resource-Definition

```shell
kubectl get crd | findstr servicemonitor
```

# Ingress (Optional)

```shell
kubectl apply -f ../scripts/ingress_kube-prometheus-stack.yaml
```

[ingress_kube-prometheus-stack.yaml](..%2Fscripts%2Fingress_kube-prometheus-stack.yaml)

append mappings below to `C:\Windows\System32\drivers\etc\hosts`:

```text
127.0.0.1 grafana.local
127.0.0.1 prometheus.local
```