# 🔐 Auth Service - Production-Grade Authentication Microservice

A robust, production-ready authentication and authorization microservice built with Spring Boot 3.x, featuring JWT-based authentication, rate limiting, comprehensive observability, and enterprise-grade security practices.

## 📋 Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Quick Start](#quick-start)
- [API Documentation](#api-documentation)
- [Configuration](#configuration)
- [Security Features](#security-features)
- [Monitoring & Observability](#monitoring--observability)
- [Development](#development)
- [Testing](#testing)
- [Deployment](#deployment)
- [Improvements Roadmap](#improvements-roadmap)

---

## ✨ Features

### Core Authentication
- ✅ **User Registration** with email validation
- ✅ **Login** with JWT token generation
- ✅ **Token Refresh** mechanism with HTTP-only cookies
- ✅ **Logout** with token invalidation
- ✅ **Role-Based Access Control (RBAC)**
- ✅ **Session Management**

### Security
- ✅ **JWT-based Authentication** (Access + Refresh tokens)
- ✅ **Rate Limiting** (Token Bucket algorithm via Bucket4j)
- ✅ **Input Validation** on all endpoints
- ✅ **Password Strength Requirements**
- ✅ **HTTP-only Cookies** for refresh tokens
- ✅ **CORS Configuration**
- ✅ **Security Headers**

### Observability
- ✅ **Distributed Tracing** (Zipkin integration)
- ✅ **Prometheus Metrics**
- ✅ **Structured Logging** (Logstash JSON format)
- ✅ **Health Checks** (Spring Boot Actuator)
- ✅ **Request ID Tracking**

### Developer Experience
- ✅ **OpenAPI/Swagger Documentation**
- ✅ **Docker & Docker Compose** support
- ✅ **Environment-based Configuration**
- ✅ **Database Migrations** (Flyway)
- ✅ **Clean Architecture** (Controller → Service → Repository)

---

## 🛠 Tech Stack

| Category | Technology |
|----------|-----------|
| Framework | Spring Boot 3.2.5 |
| Language | Java 21 |
| Security | Spring Security 6.x |
| Database | PostgreSQL 15 |
| Cache | Redis 7 |
| Auth | JWT (JJWT 0.12.6) |
| Migrations | Flyway |
| Monitoring | Prometheus, Zipkin |
| Documentation | OpenAPI 3.0 (Springdoc) |
| Rate Limiting | Bucket4j 8.x |
| Build Tool | Maven 3.9+ |
| Container | Docker |

---

## 🚀 Quick Start

### Prerequisites
- Java 21
- Maven 3.9+
- Docker & Docker Compose (optional but recommended)

### Option 1: Docker Compose (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd auth-service

# Start all services (Postgres, Redis, Zipkin, Auth Service)
docker-compose up -d

# Check logs
docker-compose logs -f auth-service

# Stop services
docker-compose down
```

The service will be available at:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Actuator**: http://localhost:8080/actuator
- **Zipkin**: http://localhost:9411

### Option 2: Local Development

```bash
# Start PostgreSQL
docker run -d --name auth-postgres \
  -e POSTGRES_DB=auth_db \
  -e POSTGRES_USER=auth_user \
  -e POSTGRES_PASSWORD=auth_password \
  -p 5432:5432 postgres:15-alpine

# Start Redis
docker run -d --name auth-redis \
  -p 6379:6379 redis:7-alpine

# Set environment variables
export DB_USERNAME=auth_user
export DB_PASSWORD=auth_password
export JWT_SECRET_KEY="your-super-secret-key-must-be-at-least-256-bits-long"

# Run the application
./mvnw spring-boot:run
```

---

## 📚 API Documentation

### Endpoints

#### Authentication Endpoints

| Method | Endpoint | Description | Rate Limit |
|--------|----------|-------------|------------|
| POST | `/api/auth/signup` | Register new user | 3 req / hour |
| POST | `/api/auth/login` | User login | 5 req / 15 min |
| POST | `/api/auth/refresh` | Refresh access token | 10 req / 10 min |
| POST | `/api/auth/logout` | User logout | - |

#### User Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/users/me` | Get current user | ✅ |
| PUT | `/api/users/me` | Update profile | ✅ |

### Swagger Documentation

Access interactive API documentation at: **http://localhost:8080/swagger-ui.html**

### Example Requests

**Signup:**
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "SecurePass123!",
    "phoneNumber": 9876543210
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'
```

**Response:**
```json
{
  "data": {
    "userId": 1,
    "jwtToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
  },
  "message": null
}
```

---

## ⚙️ Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILE` | Active Spring profile | `dev` |
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `auth_db` |
| `DB_USERNAME` | Database username | `auth_user` |
| `DB_PASSWORD` | Database password | `auth_password` |
| `REDIS_HOST` | Redis host | `localhost` |
| `REDIS_PORT` | Redis port | `6379` |
| `JWT_SECRET_KEY` | JWT signing key (min 256 bits) | ⚠️ REQUIRED |
| `DEPLOY_ENV` | Deployment environment | `development` |
| `LOG_LEVEL` | Logging level | `DEBUG` |
| `ZIPKIN_URL` | Zipkin endpoint | `http://localhost:9411/api/v2/spans` |

### JWT Configuration

```yaml
jwt:
  accessTokenExpiry: 3600000    # 1 hour
  refreshTokenExpiry: 2592000000 # 30 days
```

### Rate Limiting

```yaml
rate-limit:
  login:
    capacity: 5
    refillDuration: 900  # 15 minutes
  signup:
    capacity: 3
    refillDuration: 3600 # 1 hour
```

---

## 🔒 Security Features

### 1. Rate Limiting
- **Login**: 5 attempts per 15 minutes per IP
- **Signup**: 3 attempts per hour per IP
- **Token Bucket Algorithm** (Bucket4j)
- IP-based tracking with proxy header support

### 2. Password Requirements
- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one digit
- At least one special character (@$!%*?&)

### 3. JWT Security
- **Access Token**: 1 hour expiry
- **Refresh Token**: 30 days expiry
- HTTP-only cookies for refresh tokens
- Secure flag in production
- Session tracking for token validation

### 4. Input Validation
- Email format validation
- Phone number format validation
- XSS prevention (planned)
- SQL injection prevention (JPA)

### 5. Security Headers
- Content Security Policy
- X-Frame-Options: DENY
- XSS Protection
- HSTS (planned for production)

---

## 📊 Monitoring & Observability

### Health Checks
```bash
# Liveness & Readiness
curl http://localhost:8080/actuator/health
```

### Prometheus Metrics
```bash
# Metrics endpoint
curl http://localhost:8080/actuator/prometheus
```

**Key Metrics:**
- HTTP request duration
- Login success/failure rates
- Active sessions count
- JVM memory usage
- Database connection pool stats

### Distributed Tracing

Access Zipkin UI: **http://localhost:9411**

Features:
- Request tracing across services
- Latency analysis
- Dependency graphs
- Error tracking

### Structured Logging

JSON-formatted logs with:
- Request ID
- User ID
- Timestamp
- Log level
- Message
- Stack traces

---

## 👨‍💻 Development

### Project Structure
```
auth-service/
├── src/
│   ├── main/
│   │   ├── java/com/medishop/auth/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA entities
│   │   │   ├── repository/      # Data access layer
│   │   │   ├── service/         # Business logic
│   │   │   ├── filters/         # Security filters
│   │   │   ├── advice/          # Global handlers
│   │   │   └── exceptions/      # Custom exceptions
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/    # Flyway migrations
│   └── test/                    # Unit & integration tests
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

### Running Tests
```bash
./mvnw test
```

### Building
```bash
./mvnw clean package
```

### Running Locally
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## 🧪 Testing

### Unit Tests
- Service layer logic
- Controller endpoints
- JWT token generation/validation
- Rate limiting logic

### Integration Tests
- Database operations
- API endpoint flows
- Authentication workflows

### Security Tests
- Authorization checks
- Rate limit enforcement
- Input validation

**Coverage Goal**: 80%+

---

## 🚢 Deployment

### Docker Build
```bash
docker build -t auth-service:latest .
```

### Kubernetes (Example)
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: auth-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: auth-service
  template:
    metadata:
      labels:
        app: auth-service
    spec:
      containers:
      - name: auth-service
        image: auth-service:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILE
          value: "production"
        - name: DB_HOST
          valueFrom:
            secretKeyRef:
              name: db-secrets
              key: host
        # ... other env vars
```

### Production Checklist
- [ ] Change `JWT_SECRET_KEY` to strong random value
- [ ] Set `DEPLOY_ENV=production`
- [ ] Enable HTTPS/TLS
- [ ] Configure proper CORS origins
- [ ] Set up database backups
- [ ] Configure Redis persistence
- [ ] Set up monitoring alerts
- [ ] Implement log aggregation (ELK/Loki)
- [ ] Enable rate limiting in Redis (distributed)
- [ ] Set up CI/CD pipeline

---

## 🎯 Improvements Roadmap

### Phase 1 - Security Enhancements (Completed ✅)
- [x] Rate limiting
- [x] Input validation
- [x] API documentation
- [x] Observability setup

### Phase 2 - Advanced Features (In Progress 🔄)
- [ ] Email verification
- [ ] Password reset flow
- [ ] Two-Factor Authentication (2FA)
- [ ] OAuth2 social login (Google, GitHub)
- [ ] Refresh token rotation
- [ ] Account lockout mechanism

### Phase 3 - Production Hardening (Planned 📋)
- [ ] Comprehensive test suite
- [ ] Performance optimization
- [ ] Load testing (JMeter)
- [ ] Security audit (OWASP ZAP)
- [ ] CI/CD pipeline
- [ ] Kubernetes deployment
- [ ] High availability setup

### Phase 4 - Advanced System Design (Future 🔮)
- [ ] Event-driven architecture (Kafka)
- [ ] CQRS pattern
- [ ] Circuit breakers (Resilience4j)
- [ ] Service mesh integration
- [ ] Multi-region deployment

---

## 📖 Additional Documentation

- [PRODUCTION_GRADE_IMPROVEMENTS.md](./PRODUCTION_GRADE_IMPROVEMENTS.md) - Detailed improvement guide
- [API Documentation](http://localhost:8080/swagger-ui.html) - Interactive API docs
- [Actuator Endpoints](http://localhost:8080/actuator) - Monitoring endpoints

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the Apache License 2.0

---

## 🆘 Support

For issues and questions:
- 📧 Email: api-support@medishop.com
- 🐛 Issues: GitHub Issues
- 📖 Docs: See `/docs` directory

---

**Built with ❤️ for production-grade microservices architecture**
