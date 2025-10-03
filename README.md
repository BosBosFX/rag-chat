# RAG Chat Microservice with AI Integration

Production-ready RAG (Retrieval-Augmented Generation) system with vector search, AI-powered responses, and complete conversation management. Built with Spring Boot, PostgreSQL + pgvector, and HuggingFace Inference API.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%20+%20pgvector-blue.svg)](https://www.postgresql.org/)
[![HuggingFace](https://img.shields.io/badge/🤗%20HuggingFace-Integrated-yellow.svg)](https://huggingface.co/)
[![Tests](https://img.shields.io/badge/Tests-104%20passing-brightgreen.svg)](#testing)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 📋 Table of Contents

- [Features](#features)
- [How It Works](#how-it-works)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Development](#development)
- [Deployment](#deployment)

## ✨ Features

### 🤖 RAG & AI Integration

- ✅ **Complete RAG System** - Full retrieval-augmented generation pipeline
- ✅ **Vector Search** - Semantic search using pgvector with 384-dim embeddings
- ✅ **Document Management** - Upload, chunk, and embed documents automatically
- ✅ **AI Responses** - HuggingFace LLM integration (Zephyr-7B-Beta)
- ✅ **Source Attribution** - Track which documents were used for each response
- ✅ **Smart Chunking** - Automatic text segmentation with overlap
- ✅ **Semantic Search** - Find relevant content by meaning, not keywords

### Core Functionality

- ✅ **Chat Session Management** - Create, rename, favorite, delete sessions
- ✅ **Message Storage** - Store messages with RAG context in JSONB format
- ✅ **User Isolation** - Each user can only access their own sessions
- ✅ **Soft & Hard Delete** - Recoverable soft delete and permanent hard delete
- ✅ **Search & Filter** - Search sessions by name, filter by favorite status
- ✅ **Pagination** - Configurable pagination for all list endpoints

### Security & Performance

- ✅ **API Key Authentication** - Multiple API keys with different rate limits
- ✅ **Rate Limiting** - Per-API-key rate limiting using Bucket4j
- ✅ **CORS Support** - Configurable CORS for cross-origin requests
- ✅ **Request Logging** - Correlation ID tracking for all requests
- ✅ **Global Exception Handling** - Standardized error responses

### Production-Ready

- ✅ **Docker Support** - Full Docker & Docker Compose setup
- ✅ **Database Migrations** - Flyway for version-controlled schema
- ✅ **Health Checks** - Spring Actuator endpoints for monitoring
- ✅ **Log Monitoring** - Grafana + Loki for real-time log aggregation and analysis
- ✅ **API Documentation** - Interactive Swagger UI
- ✅ **Comprehensive Testing** - 104 tests with unit & integration coverage

## 🔄 How It Works

This microservice is a **complete RAG system** with AI integration. Here's the flow:

```
1. Upload Documents to Knowledge Base
   └─> POST /api/v1/documents
       └─> Auto-chunks text (500 chars/chunk, 50 overlap)
       └─> Generates embeddings (384-dim via HuggingFace)
       └─> Stores in pgvector

2. User Asks: "What is machine learning?"
   └─> POST /api/v1/chat
       └─> Embeds query (384-dim vector)
       └─> Searches pgvector (cosine similarity)
       └─> Retrieves top-3 relevant chunks
       └─> Builds context from chunks
       └─> Calls HuggingFace LLM (Zephyr-7B)
       └─> Generates AI response
       └─> Stores conversation + sources
       └─> Returns answer with attribution

3. User Continues Conversation
   └─> POST /api/v1/chat (with sessionId)
       └─> Retrieves relevant context again
       └─> Generates response with new context
       └─> Full history maintained
```

### What This Service Does:

- ✅ **Manages** knowledge base documents
- ✅ **Chunks** large texts automatically  
- ✅ **Generates** vector embeddings (HuggingFace API)
- ✅ **Performs** semantic vector search (pgvector)
- ✅ **Generates** AI responses (HuggingFace LLM)
- ✅ **Attributes** sources to every response
- ✅ **Stores** complete conversations with metadata
- ✅ **Provides** REST APIs for document & chat management

### Key Technologies:

- 🧮 **Vector Embeddings:** BAAI/bge-small-en-v1.5 (384-dim) - For semantic search
- 🤖 **LLM:** HuggingFaceH4/zephyr-7b-beta (7B params) - For text generation
- 🔍 **Vector DB:** PostgreSQL + pgvector extension
- 📊 **Similarity:** Cosine distance with IVFFlat indexing
- ⚡ **Performance:** ~5s per query (4s retrieval + 0.5s generation)

**📖 For complete flow explanation, see [RAG Flow Guide](docs/RAG_FLOW_EXPLANATION.md)**  
**🧠 Why 2 models? See [Models Explained](docs/MODELS_EXPLAINED.md)** - Learn the difference between Embedding and LLM

## 🛠️ Tech Stack

| Component         | Technology              | Version           |
| ----------------- | ----------------------- | ----------------- |
| Language          | Java                    | 17 (LTS)          |
| Framework         | Spring Boot             | 3.2.0             |
| Database          | PostgreSQL              | 15+               |
| **Vector Extension** | **pgvector**         | **0.1.4** 🆕      |
| Migration         | Flyway                  | 9.22.3            |
| ORM               | Spring Data JPA         | (Hibernate 6.3.1) |
| Object Mapping    | MapStruct               | 1.5.5             |
| **AI Framework**  | **LangChain4j**         | **0.27.1** 🆕     |
| **Embedding API** | **HuggingFace**         | **BAAI/bge-small** 🆕 |
| **LLM API**       | **HuggingFace**         | **Zephyr-7B** 🆕  |
| HTTP Client       | OkHttp                  | 4.12.0 🆕         |
| Rate Limiting     | Bucket4j                | 8.7.0             |
| API Documentation | SpringDoc OpenAPI       | 2.2.0             |
| **Log Monitoring** | **Grafana + Loki**     | **10.1.0 + 2.9.0** 🆕 |
| Testing           | JUnit 5, Testcontainers | Latest            |
| Build Tool        | Maven                   | 3.9+              |

## 📦 Prerequisites

- **Java 17+** (JDK)
- **Maven 3.9+**
- **Docker & Docker Compose** (for containerized setup)
- **PostgreSQL 15+** with pgvector extension (if running locally)
- **HuggingFace Account** with API token ([Setup Guide](docs/HUGGINGFACE_SETUP.md)) 🆕

## 🚀 Quick Start

### Option 1: Using Docker (Recommended)

```bash
# 1. Clone the repository
git clone <repository-url>
cd rag-chat

# 2. Get HuggingFace API Token (Required for RAG!)
# Visit: https://huggingface.co/settings/tokens
# Create token with "Inference API" permission
# See docs/HUGGINGFACE_SETUP.md for detailed guide

# 3. Set HuggingFace token
export HF_API_KEY="hf_your_token_here"

# 4. Start all services (PostgreSQL + pgAdmin + Application)
HF_API_KEY=$HF_API_KEY docker-compose up --build

# 5. Access the application
# Frontend:  http://localhost:8080/
# Grafana:   http://localhost:3000/         (Login: admin/admin)
# Swagger:   http://localhost:8080/swagger-ui.html
# pgAdmin:   http://localhost:5050
```

**⚠️ Important:** RAG features require HuggingFace token! See [HuggingFace Setup Guide](docs/HUGGINGFACE_SETUP.md)

**📊 First Time Grafana Setup:** After starting services, configure Grafana Loki data source - see [Grafana Setup Guide](docs/GRAFANA_SETUP.md)

### Option 2: Local Development

```bash
# 1. Start PostgreSQL with Docker
docker-compose up -d postgres

# 2. Configure environment variables
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=ragchat
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export SPRING_PROFILES_ACTIVE=dev

# 3. Build the project
mvn clean install

# 4. Run the application
mvn spring-boot:run
```

## ⚙️ Configuration

### Environment Variables

All configuration is managed through environment variables. See [.env.example](.env.example) for the complete list.

**Required Variables:**

```env
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=ragchat
DB_USERNAME=postgres
DB_PASSWORD=your_secure_password

# API Keys (CHANGE IN PRODUCTION!)
API_KEY_1=your-frontend-api-key
API_KEY_2=your-mobile-api-key
API_KEY_3=your-admin-api-key
```

**Optional Variables:**

```env
# Rate Limiting
API_KEY_1_RATE_LIMIT=100  # requests per minute
API_KEY_2_RATE_LIMIT=50
API_KEY_3_RATE_LIMIT=200

# Pagination
PAGINATION_DEFAULT_SIZE=20
PAGINATION_MAX_SIZE=100

# CORS
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:4200

# Application
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
```

### Profiles

- **dev** - Development mode (SQL logging, detailed errors)
- **prod** - Production mode (minimal logging, generic errors, compression)

## 📚 API Documentation

### Interactive Swagger UI

Once the application is running, access the interactive API documentation at:

**http://localhost:8080/swagger-ui.html**

### OpenAPI JSON Specification

**http://localhost:8080/v3/api-docs**

### API Endpoints

#### Chat Sessions

| Method | Endpoint                          | Description                                |
| ------ | --------------------------------- | ------------------------------------------ |
| POST   | `/api/v1/sessions`                | Create a new chat session                  |
| GET    | `/api/v1/sessions`                | List user sessions (paginated, filterable) |
| GET    | `/api/v1/sessions/{id}`           | Get session by ID                          |
| PUT    | `/api/v1/sessions/{id}/rename`    | Rename a session                           |
| PUT    | `/api/v1/sessions/{id}/favorite`  | Set favorite status                        |
| DELETE | `/api/v1/sessions/{id}`           | Soft delete session                        |
| DELETE | `/api/v1/sessions/{id}/permanent` | Hard delete session                        |

#### Chat Messages

| Method | Endpoint                                | Description                     |
| ------ | --------------------------------------- | ------------------------------- |
| POST   | `/api/v1/sessions/{sessionId}/messages` | Add a message to a session      |
| GET    | `/api/v1/sessions/{sessionId}/messages` | Get message history (paginated) |

#### RAG Chat (AI-Powered)

| Method | Endpoint        | Description                               |
| ------ | --------------- | ----------------------------------------- |
| POST   | `/api/v1/chat`  | Send message with RAG (retrieval + AI)    |

#### Document Management

| Method | Endpoint                              | Description                        |
| ------ | ------------------------------------- | ---------------------------------- |
| POST   | `/api/v1/documents`                   | Upload and process document        |
| GET    | `/api/v1/documents`                   | List documents (paginated)         |
| GET    | `/api/v1/documents/{id}`              | Get document by ID                 |
| GET    | `/api/v1/documents/{id}/chunks`       | Get document chunks with embeddings|
| DELETE | `/api/v1/documents/{id}`              | Delete document                    |

#### Health & Monitoring

| Method | Endpoint            | Description      |
| ------ | ------------------- | ---------------- |
| GET    | `/actuator/health`  | Health check     |
| GET    | `/actuator/info`    | Application info |
| GET    | `/actuator/metrics` | Metrics          |

### Authentication

All API endpoints (except health/swagger) require an API key:

```bash
# Include X-API-Key header in all requests
curl -H "X-API-Key: your-api-key-here" http://localhost:8080/api/v1/sessions
```

### Example Requests

**Create a Session:**

```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "X-API-Key: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "sessionName": "My Chat Session"
  }'
```

**Add a Message:**

```bash
curl -X POST http://localhost:8080/api/v1/sessions/{sessionId}/messages?userId=user123 \
  -H "X-API-Key: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "USER",
    "content": "Hello, how can I help?",
    "retrievedContext": {
      "source": "knowledge_base",
      "confidence": 0.95
    }
  }'
```

**List Sessions:**

```bash
curl "http://localhost:8080/api/v1/sessions?userId=user123&page=0&size=20&search=chat" \
  -H "X-API-Key: dev-frontend-key-12345"
```

## 🧪 Testing

### Run All Tests

```bash
# Run all tests (unit + integration)
mvn test

# Skip JaCoCo coverage check
mvn test -Djacoco.skip=true

# Run specific test class
mvn test -Dtest=ChatSessionServiceTest
```

### Test Statistics

- **Total Tests:** 66
- **Unit Tests:** 25
- **Integration Tests:** 41
- **Coverage:** Comprehensive (service, repository, controller layers)

### Test Technologies

- JUnit 5
- Mockito (mocking)
- AssertJ (assertions)
- Testcontainers (PostgreSQL)
- RestAssured (API testing)

## 📁 Project Structure

```
rag-chat-service/
├── src/
│   ├── main/
│   │   ├── java/com/ragchat/
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── service/             # Business logic
│   │   │   ├── repository/          # Data access
│   │   │   ├── entity/              # JPA entities
│   │   │   ├── dto/                 # Request/Response DTOs
│   │   │   ├── mapper/              # MapStruct mappers
│   │   │   ├── security/            # Security filters
│   │   │   ├── exception/           # Custom exceptions
│   │   │   ├── util/                # Utilities
│   │   │   └── RagChatApplication.java
│   │   └── resources/
│   │       ├── application.yml      # Main configuration
│   │       ├── application-dev.yml  # Development profile
│   │       ├── application-prod.yml # Production profile
│   │       └── db/migration/        # Flyway migrations
│   └── test/
│       ├── java/com/ragchat/
│       │   ├── service/             # Service unit tests
│       │   ├── repository/          # Repository integration tests
│       │   ├── mapper/              # Mapper tests
│       │   └── integration/         # API integration tests
│       └── resources/
│           └── application-test.yml # Test configuration
├── docker-compose.yml               # Docker Compose configuration
├── Dockerfile                       # Application Docker image
├── .env.example                     # Environment variables template
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

## 💻 Development

### Build the Project

```bash
# Clean and build
mvn clean install

# Build without tests
mvn clean install -DskipTests

# Build Docker image
docker build -t rag-chat-service:latest .
```

### Running Locally

```bash
# With PostgreSQL in Docker
docker-compose up -d postgres
SPRING_PROFILES_ACTIVE=dev DB_PASSWORD=postgres mvn spring-boot:run

# Or use your local PostgreSQL
SPRING_PROFILES_ACTIVE=dev \
DB_HOST=localhost \
DB_PORT=5432 \
DB_NAME=ragchat \
DB_USERNAME=postgres \
DB_PASSWORD=yourpassword \
mvn spring-boot:run
```

### Database Management

**Access pgAdmin:**

- URL: http://localhost:5050
- Email: admin@ragchat.com (or as configured in .env)
- Password: admin (or as configured in .env)

**Connect to Database:**

- Host: postgres (or localhost if running locally)
- Port: 5432
- Database: ragchat
- Username: postgres
- Password: as configured in .env

### Flyway Migrations

```bash
# Apply migrations
mvn flyway:migrate

# Repair schema history (if needed)
mvn flyway:repair

# Clean database (dev only)
mvn flyway:clean
```

## 🐳 Deployment

### Docker Compose (Full Stack)

```bash
# Start all services
docker-compose up --build

# Start in detached mode
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

### Production Deployment

```bash
# Build production image
docker build -t rag-chat-service:1.0.0 .

# Run with production profile
docker run -d \
  --name rag-chat-app \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_HOST=your-db-host \
  -e DB_PASSWORD=secure-password \
  -e API_KEY_1=your-production-key-1 \
  -e API_KEY_2=your-production-key-2 \
  -e API_KEY_3=your-production-key-3 \
  rag-chat-service:1.0.0
```

## 🔒 Security Considerations

### API Keys

- **Change default API keys before production deployment**
- Store API keys securely (e.g., AWS Secrets Manager, Azure Key Vault)
- Rotate API keys periodically
- Use different keys for different clients/applications

### Database

- Use strong passwords
- Enable SSL/TLS for database connections in production
- Regular backups
- Network isolation (private subnet)

### Application

- Always use `prod` profile in production
- Set appropriate rate limits per API key
- Monitor logs for suspicious activity
- Keep dependencies updated

## 📊 Monitoring

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

Response:

```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP" },
    "diskSpace": { "status": "UP" },
    "ping": { "status": "UP" }
  }
}
```

### Metrics

```bash
# Application metrics
curl http://localhost:8080/actuator/metrics

# Prometheus format
curl http://localhost:8080/actuator/prometheus
```

## 📊 Log Monitoring (Grafana Loki)

The system includes **Grafana + Loki** for professional log monitoring and analysis.

### Access Grafana

**URL:** http://localhost:3000  
**Login:** `admin` / `admin`

### Quick Setup (First Time - 30 seconds)

1. Open Grafana → **⚙️ Settings** → **Data sources**
2. Click **"Add data source"** → Select **"Loki"**
3. Set URL: `http://loki:3100`
4. Click **"Save & Test"** → ✅ Connected!

### Query Examples

**View all application logs:**
```
{container="ragchat-app"}
```

**Filter by trace ID (track entire request):**
```
{container="ragchat-app"} |= "traceId=fc9fe146-9548-4390"
```

**Filter by user:**
```
{container="ragchat-app"} |= "userId=demo-user"
```

**See only errors:**
```
{container="ragchat-app"} |= "ERROR"
```

**RAG operations only:**
```
{container="ragchat-app"} |= "Processing RAG query"
```

### Features

- ✅ **Real-time log streaming** (Live tail mode)
- ✅ **Correlation ID tracking** (traceId across all logs)
- ✅ **User activity tracking** (userId filtering)
- ✅ **Log level filtering** (INFO, DEBUG, WARN, ERROR)
- ✅ **Time range selection** (Last 5min, 1hr, custom)
- ✅ **Advanced queries** (LogQL with regex)

**For complete setup guide, see [Grafana Setup](docs/GRAFANA_SETUP.md)**

## 🔧 Troubleshooting

### Application won't start

**Problem:** `Failed to configure a DataSource`
**Solution:** Ensure PostgreSQL is running and connection details are correct

```bash
# Check if PostgreSQL is running
docker-compose ps postgres

# Check logs
docker-compose logs postgres
```

**Problem:** `Port 8080 already in use`
**Solution:** Change the port or stop the process using port 8080

```bash
# Find process using port 8080
lsof -i:8080

# Or change the port
export SERVER_PORT=8081
```

### Database Issues

**Problem:** Flyway migration checksum mismatch
**Solution:** Run Flyway repair

```bash
mvn flyway:repair
```

**Problem:** Cannot connect to database
**Solution:** Check connection parameters and PostgreSQL logs

```bash
# Test connection
docker exec ragchat-postgres psql -U postgres -d ragchat -c "SELECT 1"
```

### Rate Limiting Issues

**Problem:** Getting 429 Too Many Requests
**Solution:** Wait for the rate limit window to reset (1 minute) or increase the rate limit

```bash
# Increase rate limit in .env
API_KEY_1_RATE_LIMIT=200
```

## 📈 Performance

### Recommended Settings

**For up to 1,000 concurrent users:**

```yaml
DB_POOL_SIZE=20
DB_POOL_MIN_IDLE=5
```

**For high-traffic scenarios:**

- Enable Redis for distributed rate limiting
- Increase database connection pool
- Add caching layer
- Use load balancer

## ⚠️ Known Limitations

### HuggingFace Free Tier

**Issue:** Free tier has limited LLM inference access  
**Impact:** AI text generation may return fallback responses  
**Workaround:** 
- ✅ RAG retrieval **still works** (check `sources` array in response!)
- ✅ Vector search and source attribution fully operational
- 💰 Upgrade to HuggingFace Pro ($9/month) for instant LLM responses
- 🆓 Use local LLM (Ollama) as alternative

**Example Fallback Response:**
```json
{
  "response": "[AI model unavailable on free tier - RAG retrieval works!]",
  "sources": [
    {
      "title": "Your Document",
      "relevanceScore": 0.85,  ← High score = RAG worked!
      "snippet": "Retrieved content..."
    }
  ]
}
```

**See:** [HuggingFace Setup Guide](docs/HUGGINGFACE_SETUP.md) for alternatives

### Performance

**Vector Search Timing:**
- Small datasets (<1K chunks): ~100ms
- Medium datasets (1K-10K chunks): ~1-3s
- Large datasets (>10K chunks): ~3-5s

**Optimization:** Use IVFFlat index (already configured), implement caching

## 🤝 Contributing

See [FRD.MD](docs/FRD.MD) for detailed functional requirements and implementation guidelines.

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- **Northbay Team**

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- Testcontainers for integration testing
- MapStruct for compile-time mapping
- Bucket4j for rate limiting

---

**Built with ❤️ using Spring Boot**

## 📚 Complete Documentation

For comprehensive documentation, see:

### 🤖 RAG System Documentation
- **[🔄 RAG Flow Guide](docs/RAG_FLOW_EXPLANATION.md)** - Complete 9-step RAG pipeline explanation with performance metrics
- **[🤗 HuggingFace Setup](docs/HUGGINGFACE_SETUP.md)** - Token setup, model configuration, and troubleshooting
- **[🧠 Models Explained](docs/MODELS_EXPLAINED.md)** - Embedding vs LLM: What they do and why we need both
- **[📊 Grafana Monitoring](docs/GRAFANA_SETUP.md)** - Log monitoring with Grafana Loki, queries, and demo guide 🆕
- **[📖 API Examples](docs/API_EXAMPLES.md)** - Complete cURL examples including RAG chat endpoints
- **[🐳 Docker Guide](docs/DOCKER.md)** - Docker setup with HuggingFace configuration

### 📋 Project Documentation
- **[📋 RAG Technical Spec](docs/RAG_CHAT_FRD.md)** - Complete RAG implementation specifications
- **[✨ Code Quality](docs/CODE_QUALITY.md)** - Spotless & Checkstyle setup and usage guide
- **[🔧 Technical Decisions](docs/AGENT.MD)** - Implementation plan and technical choices
- **[📊 Project Summary](docs/PROJECT_SUMMARY.md)** - Project overview and statistics
- **[📝 Case Study](docs/CASE_STUDY.md)** - Original requirements
