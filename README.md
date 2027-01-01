# DevSecOps Observability Platform

An end-to-end DevSecOps project integrating automated CI/CD, code quality analysis, container vulnerability scanning, Docker deployment, real-time monitoring, centralized logging, and automated alert notifications.

## Project Overview

The **DevSecOps Observability Platform** demonstrates how DevOps automation, security practices, and observability can be integrated into a single application delivery workflow.

The project uses Jenkins to automate application build, testing, security analysis, Docker image creation, vulnerability scanning, and deployment.

Prometheus collects application metrics, Grafana visualizes application performance, and Grafana Alloy with Loki provides centralized container logging. Grafana alerting is configured to send email notifications for important application conditions.

### Key Highlights

- Automated CI/CD pipeline using Jenkins.
- Java application build and testing using Maven.
- Static code analysis using SonarQube.
- Docker image vulnerability scanning using Trivy.
- Multi-stage Docker image build.
- Resource-limited and hardened container deployment.
- Application health monitoring using Spring Boot Actuator.
- Metrics collection using Prometheus.
- Monitoring dashboards using Grafana.
- Centralized Docker container logs using Loki and Grafana Alloy.
- Automated Grafana alerting with email notifications.

## Architecture

```text
                  Developer
                      |
                      v
                 GitHub Repo
                      |
                      v
               Jenkins Pipeline
                      |
          +-----------+-----------+
          |           |           |
          v           v           v
       Maven       SonarQube     Docker
     Build/Test     Analysis    Image Build
                                  |
                                  v
                            Trivy Scan
                                  |
                                  v
                          Docker Deployment
                                  |
                                  v
                         Spring Boot App
                            Port 8001
                                  |
                 +----------------+----------------+
                 |                |                |
                 v                v                v
             Prometheus         Alloy             Actuator
                 |                |
                 v                v
              Grafana            Loki
                 |                |
                 +-------+--------+
                         |
                         v
                  Grafana Dashboard
                         |
                         v
                  Email Notifications
```

## Technology Stack

| Category | Technologies |
|---|---|
| Application | Java 21, Spring Boot |
| Build Tool | Maven |
| CI/CD | Jenkins |
| Source Control | Git, GitHub |
| Code Quality | SonarQube |
| Security Scanning | Trivy |
| Containerization | Docker |
| Metrics Collection | Prometheus |
| Visualization | Grafana |
| Log Collection | Grafana Alloy |
| Log Storage | Grafana Loki |
| Application Monitoring | Spring Boot Actuator |
| Operating Environment | Ubuntu 24.04 / WSL2 |

## CI/CD Pipeline

The Jenkins pipeline is defined in the `Jenkinsfile` and contains five stages.

### Stage 1: Build and Test

- Builds the Spring Boot application using Maven.
- Executes the application tests.
- Verifies that the application can be packaged successfully.

```bash
./mvnw clean verify
```

### Stage 2: SonarQube Analysis

- Performs static code analysis.
- Integrates SonarQube with Jenkins.
- Analyzes the project using the configured project key.

Project key:

```text
DevSecOps-Observability-Platform
```

### Stage 3: Docker Build

Builds a Docker image using the application Dockerfile.

```bash
docker build \
  -t devsecops-observability-app:latest \
  app/devsecops-observability-app
```

### Stage 4: Trivy Security Scan

Scans the generated Docker image for HIGH and CRITICAL vulnerabilities.

```bash
trivy image \
  --timeout 15m \
  --exit-code 1 \
  --severity HIGH,CRITICAL \
  devsecops-observability-app:latest
```

The pipeline fails when the configured scan finds HIGH or CRITICAL vulnerabilities.

### Stage 5: Deploy Application

Deploys the Docker image as a container.

The Jenkins pipeline uses:

- Container name: `devsecops-app`
- Application port: `8001`
- Memory limit: `512 MB`
- CPU limit: `0.5`
- Read-only root filesystem
- Temporary writable `/tmp` filesystem
- Automatic restart policy

## Application Details

The application is developed using Java 21 and Spring Boot.

Application port:

```text
8001
```

### Actuator Endpoints

| Endpoint | Purpose |
|---|---|
| `/actuator/health` | Application health |
| `/actuator/info` | Application information |
| `/actuator/metrics` | Application metrics |
| `/actuator/prometheus` | Prometheus metrics |

Example health verification:

```bash
curl http://localhost:8001/actuator/health
```

Example metrics verification:

```bash
curl http://localhost:8001/actuator/prometheus
```

## Monitoring and Observability

### Prometheus

Prometheus collects application metrics from the Spring Boot Actuator Prometheus endpoint.

Configuration:

```text
monitoring/prometheus/prometheus.yml
```

Configured scrape target:

```text
host.docker.internal:8001
```

Prometheus scrape interval:

```text
15 seconds
```

Prometheus interface:

```text
http://localhost:9090
```

Targets page:

```text
http://localhost:9090/targets
```

### Grafana

Grafana provides a dashboard for visualizing application metrics and performance.

Grafana interface:

```text
http://localhost:3000
```

Dashboard:

**DevSecOps Observability Dashboard**

The dashboard includes five monitoring panels:

1. JVM Heap Memory Usage
2. Application CPU Usage
3. HTTP Request Rate
4. HTTP Response Time
5. JVM Live Threads

Example PromQL queries:

**JVM Heap Memory Usage**

```promql
sum(jvm_memory_used_bytes{area="heap"}) / 1024 / 1024
```

**Application CPU Usage**

```promql
process_cpu_usage * 100
```

**HTTP Request Rate**

```promql
sum(rate(http_server_requests_seconds_count[1m]))
```

**HTTP Response Time (ms)**

```promql
(
  sum(rate(http_server_requests_seconds_sum[5m]))
  /
  sum(rate(http_server_requests_seconds_count[5m]))
) * 1000
```

**JVM Live Threads**

```promql
jvm_threads_live_threads
```

### Loki and Grafana Alloy

Grafana Alloy discovers Docker containers and collects their logs.

The collected logs are forwarded to Loki for centralized storage and querying.

Configuration files:

```text
monitoring/
├── alloy/
│   └── config.alloy
└── loki/
    └── loki-config.yaml
```

Loki interface:

```text
http://localhost:3100
```

Readiness verification:

```bash
curl http://localhost:3100/ready
```

Available log labels:

```bash
curl http://localhost:3100/loki/api/v1/labels
```

Grafana Explore can be used to query logs through the Loki data source.

## Alerting and Notifications

Grafana alerting is configured to monitor important application conditions.

Configured alert scenarios:

| Alert | Condition |
|---|---|
| Application Down | Application availability failure |
| High CPU Usage | CPU usage above 80% |
| High Memory Usage | JVM heap usage above 85% |

Email notifications are configured using Gmail SMTP.

> Keep SMTP credentials and other secrets outside the Git repository. Use secure credentials management.

## Project Structure

```text
devsecops-observability-platform/
│
├── Jenkinsfile
├── Dockerfile
├── pom.xml
├── mvnw
│
├── app/
│   └── devsecops-observability-app/
│       ├── Dockerfile
│       ├── pom.xml
│       ├── mvnw
│       └── src/
│           ├── main/
│           │   ├── java/
│           │   └── resources/
│           │       └── application.yaml
│           └── test/
│
└── monitoring/
    ├── prometheus/
    │   └── prometheus.yml
    │
    ├── loki/
    │   └── loki-config.yaml
    │
    └── alloy/
        └── config.alloy
```

## Installation and Setup

### Prerequisites

Install or configure the following:

- Ubuntu 24.04 or another supported Linux environment.
- Java 21.
- Docker Engine.
- Jenkins.
- SonarQube.
- Trivy.
- Prometheus.
- Grafana.
- Loki.
- Grafana Alloy.

### Step 1: Clone Repository

```bash
git clone https://github.com/napanandavardhannaidu-collab/devsecops-observability-platform.git

cd devsecops-observability-platform
```

### Step 2: Build Application

```bash
cd app/devsecops-observability-app

chmod +x mvnw

./mvnw clean verify
```

### Step 3: Build Docker Image

```bash
docker build \
  -t devsecops-observability-app:latest \
  .
```

### Step 4: Run Docker Container

```bash
docker run -d \
  --name devsecops-app \
  -p 8001:8001 \
  --memory="512m" \
  --cpus="0.5" \
  --read-only \
  --tmpfs /tmp:rw,noexec,nosuid,size=64m \
  --restart unless-stopped \
  devsecops-observability-app:latest
```

### Step 5: Verify Application

```bash
docker ps
```

```bash
curl http://localhost:8001/actuator/health
```

### Step 6: Configure Jenkins

1. Open the Jenkins dashboard.
2. Configure the required JDK and Docker access.
3. Configure the SonarQube server integration with the name `SonarQube`.
4. Add the required SonarQube authentication securely in Jenkins.
5. Ensure Trivy is installed and accessible to the Jenkins agent.
6. Create a Pipeline job named `DevSecOps-Observability-Pipeline`.
7. Connect the GitHub repository.
8. Configure the pipeline to use the repository's `Jenkinsfile`.
9. Run the pipeline.

### Step 7: Configure Monitoring

Use the configuration files under `monitoring/` to configure:

- Prometheus application scraping.
- Loki log storage.
- Grafana Alloy Docker log collection.

Configure Grafana data sources:

| Data Source | URL |
|---|---|
| Prometheus | `http://prometheus:9090` |
| Loki | `http://loki:3100` |

These service names require the monitoring containers to be connected to a common Docker network.

Import or create the DevSecOps Observability Dashboard and configure the required alert rules and email contact point.

## Verification Commands

Check running containers:

```bash
docker ps -a
```

Check application health:

```bash
curl -i http://localhost:8001/actuator/health
```

Check Prometheus metrics:

```bash
curl -s http://localhost:8001/actuator/prometheus | head -30
```

Check Loki readiness:

```bash
curl -s http://localhost:3100/ready
```

Check Loki labels:

```bash
curl -s http://localhost:3100/loki/api/v1/labels
```

Check Jenkins:

```bash
sudo systemctl status jenkins --no-pager
```

## Security Considerations

- Trivy scans the generated Docker image for HIGH and CRITICAL vulnerabilities.
- The container runs as a non-root user.
- The container uses a read-only root filesystem.
- CPU and memory resource limits are configured.
- Temporary writable storage is restricted to `/tmp`.
- Jenkins and SonarQube credentials should be stored securely.
- Gmail SMTP credentials must never be committed to GitHub.
- Avoid publishing access tokens, passwords, or private configuration values.

## Project Learning Outcomes

Through this project, I gained practical experience with:

- Building an automated Jenkins CI/CD pipeline.
- Integrating code quality analysis into CI/CD.
- Performing Docker image vulnerability scanning.
- Deploying containerized Java applications.
- Configuring Prometheus metrics collection.
- Building Grafana observability dashboards.
- Centralizing Docker logs using Loki and Alloy.
- Configuring alert rules and email notifications.
- Applying container security and resource restrictions.

## Future Enhancements

- Kubernetes-based application deployment.
- Helm-based application packaging.
- Argo CD GitOps deployment.
- Distributed tracing integration.
- Further automated security and observability improvements.

## Author

**Nanda Vardhan Naidu**

B.Tech – Computer Science and Engineering (AI & ML)

Marwadi University

GitHub: [napanandavardhannaidu-collab](https://github.com/napanandavardhannaidu-collab)

LinkedIn: [Nanda Vardhan Naidu](https://linkedin.com/in/napa-nanda-vardhan-naidu-12823b360/)

---

**Build. Secure. Deploy. Monitor.**

