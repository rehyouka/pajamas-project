# 0. Setup

[4 - Promtail & Loki.md](..%2Fsetups%2F4%20-%20Promtail%20%26%20Loki.md)

# 1. Listening (Default, but with caution)

Node down `pod-name`

```shell
kubectl get pods -n monitoring | findstr promtail
```

If no namespace is specified in scrape_configs, it means Promtail will collect logs from all namespaces in the cluster.

```shell
kubectl exec -n monitoring <pod-name> -- cat /etc/promtail/promtail.yaml | Out-File -Encoding utf8 .\promtail-config.yaml
```

# 2. Listened

pom.xml

```xml
        <dependency>
            <groupId>net.logstash.logback</groupId>
            <artifactId>logstash-logback-encoder</artifactId>
        </dependency>
        <!-- select a micrometer-tracing-bridge for u -->
<!--
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-tracing-bridge-brave</artifactId>
        </dependency>
-->
        <dependency>
            <groupId>io.micrometer</groupId>
            <artifactId>micrometer-tracing-bridge-otel</artifactId>
        </dependency>
```

logback.xml

> refer to `io.github.rehyouka.log.appender.cloud` from [appenders_cloud.xml](..%2F..%2Fautoconfigure%2Fsrc%2Fmain%2Fresources%2Flogback%2Fappenders_cloud.xml)

```xml
    <appender name="APPENDER_CLOUD" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder"/>
    </appender>
```
