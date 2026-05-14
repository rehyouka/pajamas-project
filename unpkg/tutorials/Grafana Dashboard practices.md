# Setup

- [Integration to Prometheus.md](Integration%20to%20Prometheus.md)

- [Integration to Loki.md](Integration%20to%20Loki.md)

- [Integration to tracing.md](Integration%20to%20tracing.md)

application.yml

```yaml
management:
  endpoints:
    web:
      exposure:
        include:
          - health
          - info
          - metrics
          - refresh
          - prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    tags:
      # Metric collection must be label-based
      application: ${spring.application.name}
  tracing:
    sampling:
      # for ease of test
      probability: 1.0
```

---

# Node Exporter / Nodes

- This dashboard is Preset

![variables_node_exporter_nodes_dashboard_grafana.png](..%2Fimgs%2Fvariables_node_exporter_nodes_dashboard_grafana.png)

---

# JVM (Micrometer)

- **ID** `4701`

![variables_jvm_micrometer_dashboad_grafana.png](..%2Fimgs%2Fvariables_jvm_micrometer_dashboad_grafana.png)

---

# Logs / App

Do not forget to add the tenant ID to the header when creating a loki database.

![loki_creation_datasource_grafana.png](..%2Fimgs%2Floki_creation_datasource_grafana.png)

- **ID** `13639`

![variables_logs_app_dashboard_grafana.png](..%2Fimgs%2Fvariables_logs_app_dashboard_grafana.png)

variable `app`

![variable_app_logs_app_dashboard_grafana.png](..%2Fimgs%2Fvariable_app_logs_app_dashboard_grafana.png)

---

# Spring Boot 3.x Statistics

- **ID** `19004`

![variables_spring_boot_3x_statistic_dashboard_grafana.png](..%2Fimgs%2Fvariables_spring_boot_3x_statistic_dashboard_grafana.png)