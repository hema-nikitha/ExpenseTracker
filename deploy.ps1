# Deploy the newest images from GitHub (ghcr.io) to Kubernetes on this laptop.
# Run after a push, once the CI run on GitHub is green:   .\deploy.ps1

Write-Host "Applying Kubernetes files..."
kubectl apply -f k8s/

Write-Host "Restarting so Kubernetes pulls the newest images..."
kubectl rollout restart deployment/api deployment/web -n expense-tracker

kubectl rollout status deployment/api -n expense-tracker
kubectl rollout status deployment/web -n expense-tracker

kubectl get pods -n expense-tracker
Write-Host "Done. Open http://localhost:8501"
