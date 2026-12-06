# Local Kubernetes deployment

This deployment runs PostgreSQL, the Spring backend, and the Nginx frontend in the `placement-drive` namespace. It uses local container images and a persistent volume claim for PostgreSQL.

## Requirements

- A running Kubernetes cluster with a default storage class (for example, Docker Desktop Kubernetes).
- `kubectl`, Docker, Java 17, and Node.js/npm.

## Build the images

Run these commands from the project root in PowerShell:

```powershell
Push-Location .\Placement_Management_System_Backend-main
.\mvnw.cmd package -DskipTests
docker build -t placement-backend:local .
Pop-Location

Push-Location .\Placement_frontend-main
npm ci
npm run build
docker build -t placement-frontend:local .
Pop-Location
```

The local Kubernetes cluster must be able to use images built by this Docker daemon. For a cluster such as kind or Minikube, load both images into that cluster using its image-loading command.

## Create credentials and deploy

Set the following environment variables in PowerShell without putting their values in this repository:

- `PLACEMENT_DB_PASSWORD`: a strong PostgreSQL password.
- `PLACEMENT_JWT_SECRET`: a randomly generated secret of at least 32 characters.
- `PLACEMENT_SUPERADMIN_PASSWORD`: the initial super-admin password.

Create the namespace and Kubernetes Secret, then apply the manifests:

```powershell
kubectl apply -f .\k8s\namespace.yaml
kubectl create secret generic placement-secrets `
  --namespace placement-drive `
  --from-literal=POSTGRES_USER=placement_app `
  --from-literal=POSTGRES_PASSWORD="$env:PLACEMENT_DB_PASSWORD" `
  --from-literal=APP_JWT_SECRET="$env:PLACEMENT_JWT_SECRET" `
  --from-literal=SUPERADMIN_PASSWORD="$env:PLACEMENT_SUPERADMIN_PASSWORD"
kubectl apply -k .\k8s
kubectl get pods,services,pvc --namespace placement-drive
```

To enable resume uploads, also provide Cloudinary configuration as secret data. Supply either `CLOUDINARY_URL` or all three of `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, and `CLOUDINARY_API_SECRET` when creating `placement-secrets`. Do not commit credentials or Kubernetes Secret YAML files. Kubernetes Secrets are base64-encoded by default; configure encryption at rest and restrict access for shared or production clusters.

## Open the app

With Docker Desktop Kubernetes, open <http://localhost:30080>. If the cluster does not expose NodePorts on localhost, use port forwarding:

```powershell
kubectl port-forward --namespace placement-drive service/placement-frontend 8080:80
```

Then open <http://localhost:8080>. Check backend startup and readiness with:

```powershell
kubectl get pods --namespace placement-drive
kubectl logs deployment/placement-backend --namespace placement-drive
```

PostgreSQL data is stored in the `data-placement-postgres-0` persistent volume claim. Deleting the namespace may also delete that data, depending on the cluster's storage configuration.
