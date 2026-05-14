# 1. WSL (required for Windows)

### 1.1 Installation

```shell
wsl --install
```

### 1.2 Verification

```shell
wsl -v
```

# 2. Docker Desktop

### 2.1 Installation

[Official website](https://www.docker.com/)

### 2.2 Verification

```shell
docker -v
```

# 3. Kubeadm

- An official bootstrap tool to help you maintain a Kubernetes cluster more easily.

### 3.1 Installation

![Enable kubeadm on docker desktop.png](..%2Fimgs%2FEnable%20kubeadm%20on%20docker%20desktop.png)

### 3.2 Verification

```shell
kubectl version
```

# 4. Dashboard (Optional)

- It can proxy you to do a series of things through the kubernetes cluster APIs (likes watch status, modify config-map and secret in runtime, etc.)

### 4.1 Installation

```shell
kubectl apply -f https://raw.githubusercontent.com/kubernetes/dashboard/v2.7.0/aio/deploy/recommended.yaml
```
### 4.2 Verification

```shell
kubectl get pods -n kubernetes-dashboard
```

OR

_Update the status until the end of execution_

```shell
kubectl rollout status deployment/kubernetes-dashboard -n kubernetes-dashboard
```

expected result:

```shell
NAME                                        READY   STATUS    RESTARTS   AGE
kubernetes-dashboard-xxxxxxxxxx-yyyyyy     1/1     Running   0          1m
```

### 4.3 Authorization

> For developer, It is recommended to skip it and start your journey

[A practice so excellent to recommend](https://andrewlock.net/running-kubernetes-and-the-dashboard-with-docker-desktop/)

Export the .yaml file of dashboard in use.

```shell
kubectl get deployment kubernetes-dashboard -n kubernetes-dashboard -o yaml > dashboard-deployment.yaml
```

Add the configuration below to skip logging in.

```yaml
    spec:
      containers:
      - args:
        - --auto-generate-certificates
        - --namespace=kubernetes-dashboard
        # Add such configuration will provide an option that allows you to skip logging in.
        - --enable-skip-login
        image: kubernetesui/dashboard:v2.7.0
        imagePullPolicy: Always
```

Apply the file again to cover configuration.

```shell
kubectl apply -f dashboard-deployment.yaml
```

### 4.4 Access to Dashboard

- Allows you to securely access your Kubernetes cluster's APIs through local ports without directly exposing the API Server or dealing with complex authentication

```shell
kubectl proxy
```

Now, open your browser!

```shell
http://localhost:8001/api/v1/namespaces/kubernetes-dashboard/services/https:kubernetes-dashboard:/proxy/
```

# 5. Access Policies

- select a way of policy among these three below to expose your service.

### 5.a Ingress (recommended, closer to production)

> Applies to `ClusterIP` Service

installation

```shell
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/cloud/deploy.yaml
```

verification

```shell
kubectl get pods -n ingress-nginx
kubectl get svc -n ingress-nginx
```

Add one or more mappings to your local `hosts` file

```text
127.0.0.1 <spec.rules[?].host>
```

> Don't forget that configure the rules for ingress in the Kubernetes yaml file you are about to deploy (It may be necessary to specify the `ingressClassName`).

### 5.b port-forward (an obvious choice but temporary)

```shell
kubectl port-forward service/<service-name> <port-of-container>:<port-to-expose> -n <namespace>
```

For the purpose of accessing in local.

```shell
kubectl proxy --port=<port-to-expose>
```

### 5.c NodePort

> Applies to `NodePort` Service

Service Configuration:

```yaml
apiVersion: v1
kind: Service
spec:
  type: NodePort
  ports:
    - port: 80         # Service
      targetPort: 8080 # Pod
      nodePort: 30080  # external
```

Lookup the Node-IP

```shell
kubectl get nodes -o wide
```

Usage:

```shell
http://<Node-IP>:<nodePort/external>
```

# 6. No Dockerfile, No Image

> This is not only a very simple example, but also very practical

```dockerfile
FROM eclipse-temurin:21-jre

WORKDIR /app

# Using project.build.finalName in pom.xml can control the name of jar as you like
COPY target/a-containerd-SNAPSHOT.jar app.jar

EXPOSE 8080

# It's that so simple
ENTRYPOINT ["java", "-jar", "app.jar"]
```

# 7. Chocolatey

> A Package Manager for Windows to install `Helm`

```shell
# installation
Set-ExecutionPolicy Bypass -Scope Process -Force; [System.Net.ServicePointManager]::SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; iex ((New-Object System.Net.WebClient).DownloadString('https://community.chocolatey.org/install.ps1'))

# validation
choco -v
```

# 8. Helm

> A package manager for Kubernetes with many power features

### 8.1 Setup

```shell
# installs via Chocolatey
choco install kubernetes-helm

# validation
helm version
```

### 8.2 Initialization

```shell
helm create <the directory name of chart>
```

### 8.3 Edition

- Add items to `dependencies` in `Chart.yaml`, if depends on charts
- Add or edit values.yaml as property file
- Add necessary yaml file under `/templates`
- Remove unnecessary files

### 8.4 Fetch `.tgz` files of dependent Charts

```shell
# helm repo list
# helm repo remove <name>
# helm repo add <name> <location>

# do not forget to execute if repo changes
# helm repo update

# do fetch
# execute under the directory of chart plz.
helm dependency update
```

# 9. The last Step

[A cross-platform script to bootstrap](..%2Freferences%2Fhacks%2Fa-helm-app-bootstrap.py)

```shell
# optional but recommended
# syntax validation
helm lint --values <values.yaml files> <release name>

# optional but recommended
# print or export the final configuration composited
helm template <release name> <Chart directory> --namespace <namespace> --values <values.yaml files> [ > <composited file to export> ]

# optional but recommended
# do a dry run
helm install <release name> <Chart directory> --namespace <namespace> --values <values.yaml files> --dry-run --debug

# one-click
# just do double-execution if uninstall (namespace existed)
py a-helm-app-bootstrap.py [-h] -n [release name] -e [active profile] [-r root_path]

# optional but recommended
# ----- there are steps below to validate whether work well -----

# watch pods statuses
kubectl get pods -n <namespace>
# watch service statuses
kubectl get svc -n <namespace>
# watch ingress statuses
kubectl get ingress -n a-containerd
```

---

[A practice built well is like the one done above](https://github.com/rehyouka/a-containerd)