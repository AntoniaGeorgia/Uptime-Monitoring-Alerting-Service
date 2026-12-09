# Deploying PingWatch to Azure

PingWatch runs on **Azure Container Apps** with **Azure Database for PostgreSQL**. The Docker image is built by
GitHub Actions and published to GitHub Container Registry (`ghcr.io`).

> Azure resources cost money. An Azure for Students subscription includes free credit. Check the prices in the Azure
> portal before you create anything, and delete the resource group when you no longer need it:
> `az group delete -n pingwatch-rg`

## 1. Publish the image

Push to `main`. The `publish` job builds the image `ghcr.io/<your-username-lowercase>/pingwatch`.

Make the package public so Azure can pull it: on GitHub, open your profile, then **Packages → pingwatch →
Package settings → Change visibility → Public**.

## 2. Create the Azure resources

Install the [Azure CLI](https://learn.microsoft.com/cli/azure/install-azure-cli), then run the commands below.
Replace `<unique>` with something unique (for example your initials and a number) and choose a strong password.

```bash
az login
az extension add --name containerapp --upgrade
az provider register --namespace Microsoft.App
az provider register --namespace Microsoft.OperationalInsights

az group create --name pingwatch-rg --location westeurope

az postgres flexible-server create \
  --resource-group pingwatch-rg \
  --name pingwatch-db-<unique> \
  --location westeurope \
  --tier Burstable --sku-name Standard_B1ms \
  --storage-size 32 --version 16 \
  --admin-user pingwatch --admin-password '<strong-password>' \
  --public-access 0.0.0.0

az postgres flexible-server db create \
  --resource-group pingwatch-rg \
  --server-name pingwatch-db-<unique> \
  --database-name pingwatch

az containerapp env create \
  --resource-group pingwatch-rg \
  --name pingwatch-env \
  --location westeurope

az containerapp create \
  --resource-group pingwatch-rg \
  --name pingwatch \
  --environment pingwatch-env \
  --image ghcr.io/<your-username-lowercase>/pingwatch:latest \
  --target-port 8090 --ingress external \
  --cpu 0.5 --memory 1.0Gi \
  --min-replicas 1 --max-replicas 1 \
  --secrets db-password='<strong-password>' \
  --env-vars \
    DB_URL='jdbc:postgresql://pingwatch-db-<unique>.postgres.database.azure.com:5432/pingwatch?sslmode=require' \
    DB_USER=pingwatch \
    DB_PASSWORD=secretref:db-password
```

`--min-replicas 1` keeps one instance running all the time, which the scheduled checks need.

Get the public URL:

```bash
az containerapp show -g pingwatch-rg -n pingwatch --query properties.configuration.ingress.fqdn -o tsv
```

## 3. Email alerts (optional)

With a Gmail account, create an [app password](https://myaccount.google.com/apppasswords), then:

```bash
az containerapp secret set -g pingwatch-rg -n pingwatch --secrets mail-password='<app-password>'

az containerapp update -g pingwatch-rg -n pingwatch --set-env-vars \
  SPRING_MAIL_HOST=smtp.gmail.com \
  SPRING_MAIL_PORT=587 \
  SPRING_MAIL_USERNAME=<you>@gmail.com \
  SPRING_MAIL_PASSWORD=secretref:mail-password \
  ALERT_EMAIL_FROM=<you>@gmail.com \
  ALERT_EMAIL_TO=<you>@gmail.com
```

## 4. Automatic deployment from GitHub Actions

Create a service principal that can only manage the `pingwatch-rg` resource group:

```bash
az ad sp create-for-rbac \
  --name pingwatch-github \
  --role contributor \
  --scopes /subscriptions/$(az account show --query id -o tsv)/resourceGroups/pingwatch-rg \
  --json-auth
```

Copy the whole JSON output. On GitHub, open the repository, go to **Settings → Secrets and variables → Actions →
New repository secret**, name it `AZURE_CREDENTIALS` and paste the JSON.

From now on, every push to `main` runs the tests, publishes a new image and deploys it.

If your subscription does not allow creating service principals, deploy manually after each push:

```bash
az containerapp update -g pingwatch-rg -n pingwatch --image ghcr.io/<your-username-lowercase>/pingwatch:latest
```
