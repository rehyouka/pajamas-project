# Installation

- It itself is also a Docker container.
- Makes it easy to quickly apply images built locally.

1. Check if the port is in use

```powershell
Get-NetTCPConnection -LocalPort 5000 -ErrorAction SilentlyContinue
```

2. Execute once
```shell
docker run -d -p 5000:5000 --name local-registry --restart=always registry:2
```

3. Check the deployment status of local-registry as a container
```shell
docker ps --filter name=local-registry
```

4. docker logs local-registry
```shell
docker logs local-registry
```

```powershell
time="2026-04-24T15:43:53.642786638Z" level=warning msg="No HTTP secret provided - generated random secret. This may cause problems with uploads if multiple registries are behind a load-balancer. To provide a shared secret, fill in http.secret in the configuration file or set the REGISTRY_HTTP_SECRET environment variable." go.version=go1.20.8 instance.id=7bf6384d-9724-4fff-b84d-a2a8079de2cc service=registry version=2.8.3
time="2026-04-24T15:43:53.642948509Z" level=info msg="redis not configured" go.version=go1.20.8 instance.id=7bf6384d-9724-4fff-b84d-a2a8079de2cc service=registry version=2.8.3
time="2026-04-24T15:43:53.643020865Z" level=info msg="using inmemory blob descriptor cache" go.version=go1.20.8 instance.id=7bf6384d-9724-4fff-b84d-a2a8079de2cc service=registry version=2.8.3
time="2026-04-24T15:43:53.642872064Z" level=info msg="Starting upload purge in 4m0s" go.version=go1.20.8 instance.id=7bf6384d-9724-4fff-b84d-a2a8079de2cc service=registry version=2.8.3
# Indicates: Listening on port 5000
time="2026-04-24T15:43:53.674823762Z" level=info msg="listening on [::]:5000" go.version=go1.20.8 instance.id=7bf6384d-9724-4fff-b84d-a2a8079de2cc service=registry version=2.8.3
```

# Usage

> Do not forget to add 'host & port' of Local registry

### Image building

```powershell
PS D:\Projects\a-containerd-qwen> docker build -t localhost:5000/qwen-app:test .
[+] Building 0.1s (8/8) FINISHED                                                                                                               docker:desktop-linux
 => [internal] load build definition from Dockerfile                                                                                                           0.0s
 => => transferring dockerfile: 184B                                                                                                                           0.0s 
 => [internal] load metadata for docker.io/library/eclipse-temurin:21-jre                                                                                      0.0s 
 => [internal] load .dockerignore                                                                                                                              0.0s 
 => => transferring context: 2B                                                                                                                                0.0s 
 => [1/3] FROM docker.io/library/eclipse-temurin:21-jre                                                                                                        0.0s 
 => [internal] load build context                                                                                                                              0.0s 
 => => transferring context: 78B                                                                                                                               0.0s 
 => CACHED [2/3] WORKDIR /app                                                                                                                                  0.0s 
 => CACHED [3/3] COPY target/a-containerd-qwen.jar app.jar                                                                                                     0.0s 
 => exporting to image                                                                                                                                         0.0s 
 => => exporting layers                                                                                                                                        0.0s 
 => => writing image sha256:fd378fa3613b530fee57fc271c5e290935fa4fe774af55d4ed4124957dc3920c                                                                   0.0s 
 => => naming to localhost:5000/qwen-app:test                                                                                                                  0.0s 

View build details: docker-desktop://dashboard/build/desktop-linux/desktop-linux/nqh6rubvt4rhmx81cy7hpwbvd
```

### Image Pushing (For Registry only)

```powershell
PS D:\Projects\a-containerd-qwen> docker push localhost:5000/qwen-app:test
The push refers to repository [localhost:5000/qwen-app]
3960a8733120: Pushed
ac4434d4a644: Layer already exists
2a18b0422d48: Layer already exists
429aafc07cb6: Layer already exists
f755ac46bf52: Layer already exists
9d7c27b893d8: Layer already exists
a8346d259389: Layer already exists
test: digest: sha256:d6c4c32aecb7641dfd32abdba3cd8184bc76ff57f536b0aa96e4735a7967c12c size: 1786
PS D:\Projects\a-containerd-qwen> docker images qwen-app:test                         
REPOSITORY   TAG       IMAGE ID       CREATED         SIZE
qwen-app     test      fd378fa3613b   5 minutes ago   355MB
```

### Helm template yaml

```yaml
apiVersion: apps/v1
kind: Deployment
spec:
  template:
    spec:
      containers:
        - name: {{ .Release.Name }}-app
          image: "localhost:5000/{{ .Release.Name }}-app:test"
          imagePullPolicy: Always
```