# 0. Setup

[kube-prometheus-stack](..%2Fsetups%2F3%20-%20kube-prometheus-stack.md)

# 1. Listening (Default, but with caution)

```shell
kubectl get prometheus -n monitoring -o yaml | findstr /C:"serviceMonitorNamespaceSelector" /C:"serviceMonitorSelector" /A2
```

```powershell
FINDSTR: 忽略 /A
FINDSTR: 忽略 /2
    # listening service-monitor from all namespaces
    serviceMonitorNamespaceSelector: {}
    # listening service-monitor within all lables
    serviceMonitorSelector: {}
```

# 2. Listened

pom.xml

```xml
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-registry-prometheus</artifactId>
        </dependency>
```

application.yml

```yaml
management:
  endpoints:
    web:
      exposure:
        include:
          - prometheus
```

a service-monitor

```yaml
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: {{ .Release.Name }}-monitor
  namespace: {{ .Release.Namespace }}
  labels:
    app.kubernetes.io/name: {{ .Release.Name }}
spec:
  selector:
    matchLabels:
      # metadata.labels of Service should have label below in same
      app.kubernetes.io/name: {{ .Release.Name }}
  namespaceSelector:
    matchNames:
      - {{ .Release.Namespace }}
  endpoints:
    - port: http
      # matches the prometheus endpoint of application
      path: /actuator/prometheus
      interval: 30s
```