# Installation

```shell
helm repo list
```

```shell
helm repo add ingress-nginx https://kubernetes.github.io/ingress-nginx
```

```shell
helm repo update
```

```shell
helm repo list
```

```shell
helm upgrade --install ingress-nginx ingress-nginx/ingress-nginx --namespace ingress-nginx --create-namespace
```

# Validation

```shell
kubectl get pods -n ingress-nginx -w
```