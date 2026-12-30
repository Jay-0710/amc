# LocalBiz SaaS Platform — AWS Production Deployment Guide

## 1. Production Architecture Overview

```
                                  [ Route 53 (DNS) ]
                                          |
                        +-----------------+-----------------+
                        |                                   |
              [ CloudFront (CDN) ]                 [ Application Load Balancer ]
                        |                                   |
              [ S3 (Static Frontend) ]             [ ECS Fargate (Spring Boot) ]
                                                            |
                                        +-------------------+-------------------+
                                        |                                       |
                             [ Amazon DocumentDB ]                       [ Amazon S3 ]
                             (MongoDB Compatible)                   (Customer Attachments)
```

---

## 2. Infrastructure Components

### 2.1 Static Frontend Hosting
- **AWS S3**: Bucket hosting production build output from `frontend/dist/`.
- **CloudFront**: Global CDN distribution with HTTPS SSL certificate from AWS Certificate Manager (ACM). Configured with default root object `index.html` and custom 404/403 error page routing to `/index.html` (for React client-side routing).

### 2.2 Backend Application (Spring Boot API)
- **AWS ECS (Elastic Container Service) with Fargate**:
  - Container image built via Dockerfile and stored in **AWS ECR**.
  - Task Definition: 1-2 vCPU, 2-4 GB RAM, auto-scaled on CPU / memory utilization.
- **Application Load Balancer (ALB)**:
  - HTTPS listener on port 443 with ACM certificate.
  - Sticky sessions enabled (Cookie: `JSESSIONID`) with duration 1 day.
  - Health check path: `/actuator/health`.

### 2.3 Database
- **Amazon DocumentDB (MongoDB 5.0+ Compatible)**:
  - Multi-AZ cluster for high availability.
  - Automated backups, TLS encryption in transit, and KMS encryption at rest.
  - VPC peering between ECS task subnet and DocumentDB subnet.

---

## 3. Deployment Steps

### 3.1 Containerize Spring Boot
```dockerfile
FROM eclipse-temurin:21-jre-alpine
VOLUME /tmp
COPY amc-service/target/amc-service-*.jar app.jar
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app.jar"]
```
Build and push to ECR:
```bash
docker build -t localbiz-backend .
docker tag localbiz-backend:latest <AWS_ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com/localbiz-backend:latest
docker push <AWS_ACCOUNT_ID>.dkr.ecr.<REGION>.amazonaws.com/localbiz-backend:latest
```

### 3.2 Deploy Frontend to S3 & Invalidate CloudFront
```bash
cd frontend
npm run build
aws s3 sync dist/ s3://localbiz-frontend-production/ --delete
aws cloudfront create-invalidation --distribution-id <DISTRIBUTION_ID> --paths "/*"
```

---

## 4. Production Security Hardening Checklist
- [x] Rotate root Super Admin password immediately following first startup.
- [x] Enforce TLS 1.3 across CloudFront and ALB.
- [x] Configure AWS WAF (Web Application Firewall) on CloudFront with rate limiting and OWASP Core Rule Set.
- [x] Store MongoDB credentials and secret keys in **AWS Secrets Manager** or **AWS Systems Manager Parameter Store**.
