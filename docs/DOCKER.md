# Docker Guide

Complete guide for running the RAG Chat Storage Microservice with Docker.

## Table of Contents

- [Services](#services)
- [Quick Start](#quick-start)
- [Docker Commands](#docker-commands)
- [Configuration](#configuration)
- [Accessing Services](#accessing-services)
- [Troubleshooting](#troubleshooting)

---

## Services

The docker-compose.yml defines 4 services:

### 1. PostgreSQL (Database)

- **Image:** postgres:15-alpine
- **Container:** ragchat-postgres
- **Port:** 5432
- **Volume:** postgres_data (persistent)
- **Health Check:** pg_isready

### 2. pgAdmin (Database Management UI)

- **Image:** dpage/pgadmin4:latest
- **Container:** ragchat-pgadmin
- **Port:** 5050
- **Volume:** pgadmin_data (persistent)
- **Depends on:** PostgreSQL

### 3. Redis (Optional - Future Use)

- **Image:** redis:7-alpine
- **Container:** ragchat-redis
- **Port:** 6379
- **Volume:** redis_data (persistent)
- **Profile:** redis (start with `--profile redis`)

### 4. Application (RAG Chat Service)

- **Build:** From Dockerfile (multi-stage)
- **Container:** ragchat-app
- **Port:** 8080
- **Depends on:** PostgreSQL
- **Health Check:** /actuator/health

---

## Quick Start

### Start All Services

```bash
# Build and start PostgreSQL + pgAdmin + Application
docker-compose up --build

# Start in detached mode (background)
docker-compose up --build -d
```

### Start Individual Services

```bash
# Only PostgreSQL
docker-compose up -d postgres

# PostgreSQL + pgAdmin
docker-compose up -d postgres pgadmin

# With Redis (optional)
docker-compose --profile redis up -d
```

### Stop Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (deletes data!)
docker-compose down -v

# Stop specific service
docker-compose stop app
```

---

## Docker Commands

### View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f app
docker-compose logs -f postgres

# Last 100 lines
docker-compose logs --tail=100 app
```

### Check Status

```bash
# List all containers
docker-compose ps

# Detailed info
docker-compose ps -a
```

### Restart Services

```bash
# Restart all
docker-compose restart

# Restart specific service
docker-compose restart app
```

### Rebuild Application

```bash
# Rebuild and restart app only
docker-compose up --build -d app

# Force rebuild (no cache)
docker-compose build --no-cache app
docker-compose up -d app
```

### Execute Commands in Containers

```bash
# PostgreSQL - psql shell
docker exec -it ragchat-postgres psql -U postgres -d ragchat

# Application - bash shell
docker exec -it ragchat-app sh

# PostgreSQL - run SQL
docker exec ragchat-postgres psql -U postgres -d ragchat -c "SELECT COUNT(*) FROM chat_sessions;"
```

---

## Configuration

### Environment Variables

Create a `.env` file in the project root (or use `.env.example` as template):

```env
# Database
DB_NAME=ragchat
DB_USERNAME=postgres
DB_PASSWORD=your_secure_password

# API Keys
API_KEY_1=frontend_key_change_in_production
API_KEY_2=mobile_key_change_in_production
API_KEY_3=admin_key_change_in_production

# pgAdmin
PGADMIN_EMAIL=admin@ragchat.com
PGADMIN_PASSWORD=admin

# Application
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
```

### Custom docker-compose.override.yml

For local development customizations:

```yaml
# docker-compose.override.yml
version: "3.8"

services:
  app:
    environment:
      - JAVA_OPTS=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005
    ports:
      - "5005:5005" # Remote debugging
```

---

## Accessing Services

### Application API

```bash
# Check health
curl http://localhost:8080/actuator/health

# Swagger UI
open http://localhost:8080/swagger-ui.html

# Test API
curl -H "X-API-Key: dev-frontend-key-12345" \
  "http://localhost:8080/api/v1/sessions?userId=user123"
```

### pgAdmin (Database UI)

1. Open browser: **http://localhost:5050**
2. Login:
   - Email: `admin@ragchat.com`
   - Password: `admin`
3. Add Server:
   - Name: RAG Chat DB
   - Host: `postgres` (container name)
   - Port: `5432`
   - Database: `ragchat`
   - Username: `postgres`
   - Password: as configured in .env

### PostgreSQL (Direct Connection)

```bash
# From host machine
psql -h localhost -p 5432 -U postgres -d ragchat

# Using Docker exec
docker exec -it ragchat-postgres psql -U postgres -d ragchat
```

### Redis (When Enabled)

```bash
# Redis CLI
docker exec -it ragchat-redis redis-cli

# With password
docker exec -it ragchat-redis redis-cli -a your_redis_password

# Test connection
docker exec ragchat-redis redis-cli ping
```

---

## Dockerfile Explanation

### Multi-Stage Build

**Stage 1: Build**

```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
```

- Uses Maven with Java 17
- Downloads dependencies
- Compiles and packages the application
- Creates JAR file in `/app/target/`

**Stage 2: Runtime**

```dockerfile
FROM eclipse-temurin:17-jre-alpine
```

- Lightweight Alpine Linux with JRE 17
- Non-root user for security
- Only includes the JAR file
- ~200MB final image size

### Health Check

The Dockerfile includes a health check:

```dockerfile
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1
```

- Checks every 30 seconds
- Waits 40 seconds for app to start
- Uses Spring Actuator health endpoint

---

## Troubleshooting

### Application Won't Start

**Check application logs:**

```bash
docker-compose logs app
```

**Common issues:**

1. **Port already in use:**

```bash
# Change port in .env
SERVER_PORT=8081
```

2. **Database connection failed:**

```bash
# Check PostgreSQL is running
docker-compose ps postgres

# Check PostgreSQL logs
docker-compose logs postgres
```

3. **Flyway migration error:**

```bash
# Access database and repair
docker exec ragchat-postgres psql -U postgres -d ragchat

# In psql:
SELECT * FROM flyway_schema_history;

# Repair migrations (from host)
mvn flyway:repair -Dflyway.url=jdbc:postgresql://localhost:5432/ragchat \
  -Dflyway.user=postgres -Dflyway.password=postgres
```

### PostgreSQL Issues

**Container won't start:**

```bash
# Check logs
docker-compose logs postgres

# Remove old volume and restart
docker-compose down -v
docker-compose up -d postgres
```

**Connection refused:**

```bash
# Check if port is exposed
docker-compose ps postgres

# Test connection
docker exec ragchat-postgres pg_isready -U postgres
```

### pgAdmin Issues

**Can't connect to database:**

- Use hostname: `postgres` (not `localhost`)
- Ensure PostgreSQL container is running
- Check credentials match .env file

**Forgot password:**

```bash
# Reset by removing volume
docker-compose down
docker volume rm rag-chat_pgadmin_data
docker-compose up -d pgadmin
```

### Performance Issues

**Slow queries:**

```bash
# Increase database pool size in .env
DB_POOL_SIZE=20

# Check database stats
docker exec ragchat-postgres psql -U postgres -d ragchat -c "
SELECT schemaname, tablename, n_live_tup, n_dead_tup
FROM pg_stat_user_tables;
"
```

**High memory usage:**

```bash
# Limit Java heap size in docker-compose.yml
environment:
  - JAVA_OPTS=-Xmx512m -Xms256m
```

---

## Data Management

### Backup Database

```bash
# Backup to file
docker exec ragchat-postgres pg_dump -U postgres ragchat > backup.sql

# Backup to compressed file
docker exec ragchat-postgres pg_dump -U postgres ragchat | gzip > backup.sql.gz
```

### Restore Database

```bash
# From SQL file
docker exec -i ragchat-postgres psql -U postgres ragchat < backup.sql

# From compressed file
gunzip -c backup.sql.gz | docker exec -i ragchat-postgres psql -U postgres ragchat
```

### Reset Database

```bash
# Stop application
docker-compose stop app

# Drop and recreate database
docker exec ragchat-postgres psql -U postgres -c "DROP DATABASE ragchat;"
docker exec ragchat-postgres psql -U postgres -c "CREATE DATABASE ragchat;"

# Restart application (Flyway will run migrations)
docker-compose up -d app
```

---

## Production Deployment

### Production docker-compose.yml

Create `docker-compose.prod.yml`:

```yaml
version: "3.8"

services:
  app:
    image: rag-chat-service:1.0.0
    restart: always
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_HOST: ${DB_HOST}
      DB_PASSWORD: ${DB_PASSWORD}
      API_KEY_1: ${API_KEY_1}
      API_KEY_2: ${API_KEY_2}
      API_KEY_3: ${API_KEY_3}
    ports:
      - "8080:8080"
    networks:
      - app-network
    deploy:
      resources:
        limits:
          cpus: "2"
          memory: 1G
        reservations:
          cpus: "0.5"
          memory: 512M

networks:
  app-network:
    external: true
```

**Deploy:**

```bash
docker-compose -f docker-compose.prod.yml up -d
```

### Environment-Specific Builds

```bash
# Build for production
docker build -t rag-chat-service:prod \
  --build-arg SPRING_PROFILE=prod .

# Tag for registry
docker tag rag-chat-service:1.0.0 your-registry/rag-chat-service:1.0.0

# Push to registry
docker push your-registry/rag-chat-service:1.0.0
```

---

## Monitoring with Docker

### View Resource Usage

```bash
# Real-time stats
docker stats ragchat-app ragchat-postgres

# One-time stats
docker stats --no-stream
```

### Container Health

```bash
# Check health status
docker inspect ragchat-app --format='{{.State.Health.Status}}'

# View health check logs
docker inspect ragchat-app --format='{{json .State.Health}}' | jq '.'
```

---

## Network & Volumes

### Inspect Network

```bash
# List networks
docker network ls

# Inspect bridge network
docker network inspect rag-chat_ragchat-network
```

### Manage Volumes

```bash
# List volumes
docker volume ls | grep rag-chat

# Inspect volume
docker volume inspect rag-chat_postgres_data

# Backup volume
docker run --rm \
  -v rag-chat_postgres_data:/data \
  -v $(pwd):/backup \
  alpine tar czf /backup/postgres-backup.tar.gz /data
```

---

## CI/CD Integration

### Build in CI Pipeline

```bash
# Build without cache
docker build --no-cache -t rag-chat-service:latest .

# Build with specific version
docker build -t rag-chat-service:${GIT_TAG} .

# Multi-platform build
docker buildx build --platform linux/amd64,linux/arm64 -t rag-chat-service:latest .
```

---

**For local development tips, see [README.md](../README.md)**

---

## 🤗 HuggingFace Configuration

### Environment Variables for RAG

The RAG system requires HuggingFace Inference API configuration. Add these to your `docker-compose.yml`:

```yaml
services:
  app:
    environment:
      # HuggingFace API Configuration
      HF_API_KEY: ${HF_API_KEY} # Required! Get from huggingface.co
      HF_EMBEDDING_MODEL: ${HF_EMBEDDING_MODEL:-BAAI/bge-small-en-v1.5}
      HF_LLM_MODEL: ${HF_LLM_MODEL:-HuggingFaceH4/zephyr-7b-beta}

      # RAG System Configuration
      RAG_CHUNK_SIZE: ${RAG_CHUNK_SIZE:-500}
      RAG_CHUNK_OVERLAP: ${RAG_CHUNK_OVERLAP:-50}
      RAG_TOP_K_RESULTS: ${RAG_TOP_K_RESULTS:-3}
      RAG_SIMILARITY_THRESHOLD: ${RAG_SIMILARITY_THRESHOLD:-0.7}
```

### Quick Setup

1. **Get HuggingFace Token:**

   ```bash
   # Visit: https://huggingface.co/settings/tokens
   # Create token with "Inference API" permission
   # Copy token: hf_xxxxxxxxxxxxx
   ```

2. **Set Environment Variable:**

   ```bash
   export HF_API_KEY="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"
   ```

3. **Start Services:**
   ```bash
   HF_API_KEY=$HF_API_KEY docker-compose up -d
   ```

### Configuration Reference

| Variable                     | Default                      | Description                           |
| ---------------------------- | ---------------------------- | ------------------------------------- |
| **HF_API_KEY**               | **(required)**               | Your HuggingFace API token            |
| **HF_EMBEDDING_MODEL**       | BAAI/bge-small-en-v1.5       | Model for text embeddings (384-dim)   |
| **HF_LLM_MODEL**             | HuggingFaceH4/zephyr-7b-beta | Model for text generation (7B params) |
| **RAG_CHUNK_SIZE**           | 500                          | Characters per document chunk         |
| **RAG_CHUNK_OVERLAP**        | 50                           | Overlap between chunks (for context)  |
| **RAG_TOP_K_RESULTS**        | 3                            | Number of chunks to retrieve          |
| **RAG_SIMILARITY_THRESHOLD** | 0.7                          | Minimum similarity score (0.0-1.0)    |

### Model Options

#### Embedding Models (Free Tier ✅):

| Model                                   | Dimensions | Speed  | Recommended     |
| --------------------------------------- | ---------- | ------ | --------------- |
| **BAAI/bge-small-en-v1.5**              | 384        | Fast   | ✅ Yes          |
| sentence-transformers/all-MiniLM-L6-v2  | 384        | Fast   | OK              |
| sentence-transformers/all-mpnet-base-v2 | 768        | Slower | Better accuracy |

#### LLM Models (Pro Tier 💰):

| Model                              | Size | Speed  | Recommended |
| ---------------------------------- | ---- | ------ | ----------- |
| **HuggingFaceH4/zephyr-7b-beta**   | 7B   | Fast   | ✅ Yes      |
| mistralai/Mistral-7B-Instruct-v0.1 | 7B   | Fast   | Good        |
| google/flan-t5-xl                  | 3B   | Faster | OK          |

**Note:** Large LLMs require HuggingFace Pro ($9/month) for instant inference. Free tier will return fallback responses.

### Tuning RAG Parameters

#### Chunk Size:

```yaml
RAG_CHUNK_SIZE: 500 # Default
```

- **Smaller (200-300):** Better precision, more chunks
- **Larger (800-1000):** More context, fewer chunks
- **Recommendation:** 500 for general use, 300 for FAQs

#### Chunk Overlap:

```yaml
RAG_CHUNK_OVERLAP: 50 # Default
```

- **Smaller (20-30):** Less redundancy
- **Larger (100-150):** Better context continuity
- **Recommendation:** 10% of chunk size

#### Top-K Results:

```yaml
RAG_TOP_K_RESULTS: 3 # Default
```

- **Fewer (1-2):** Faster, more focused
- **More (5-10):** More context, slower
- **Recommendation:** 3-5 for most use cases

#### Similarity Threshold:

```yaml
RAG_SIMILARITY_THRESHOLD: 0.7 # Default
```

- **Higher (0.8-0.9):** Only very relevant docs
- **Lower (0.5-0.6):** More results, less precise
- **Recommendation:** 0.7 for balanced results

### Troubleshooting

**Issue:** Services fail to start

```bash
# Check logs
docker-compose logs app | grep "HuggingFace"

# Common issues:
# - HF_API_KEY not set
# - Invalid token
# - Network connectivity
```

**Issue:** Embeddings fail (500 error)

```bash
# Test HF API directly
curl -X POST "https://router.huggingface.co/hf-inference/models/BAAI/bge-small-en-v1.5" \
  -H "Authorization: Bearer $HF_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{"inputs": "test"}'

# Should return: array of 384 floats
```

**Issue:** Fallback responses

- ✅ This is expected on free tier!
- ✅ Check `sources` array - RAG still works
- ⚠️ Upgrade to Pro for full LLM responses

### Complete docker-compose.yml Example

```yaml
version: "3.8"

services:
  postgres:
    image: pgvector/pgvector:pg15
    container_name: ragchat-postgres
    environment:
      POSTGRES_DB: ragchat
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  app:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: ragchat-app
    ports:
      - "8080:8080"
    environment:
      # Database
      DB_HOST: postgres
      DB_PORT: 5432
      DB_NAME: ragchat
      DB_USERNAME: postgres
      DB_PASSWORD: postgres

      # API Keys
      API_KEY_1: dev-frontend-key-12345

      # HuggingFace (RAG)
      HF_API_KEY: ${HF_API_KEY}
      HF_EMBEDDING_MODEL: BAAI/bge-small-en-v1.5
      HF_LLM_MODEL: HuggingFaceH4/zephyr-7b-beta

      # RAG Configuration
      RAG_CHUNK_SIZE: 500
      RAG_CHUNK_OVERLAP: 50
      RAG_TOP_K_RESULTS: 3
      RAG_SIMILARITY_THRESHOLD: 0.7
    depends_on:
      - postgres
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

volumes:
  postgres_data:
```

### Start Command

```bash
# Set HF token and start
export HF_API_KEY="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"
HF_API_KEY=$HF_API_KEY docker-compose up -d

# Verify startup
docker-compose ps
docker-compose logs app | grep "initialized"
```

**Expected output:**

```
EmbeddingService initialized with model: BAAI/bge-small-en-v1.5 (384D)
HuggingFaceService initialized with LLM model: HuggingFaceH4/zephyr-7b-beta
```

---

**For detailed HuggingFace setup:** See [HUGGINGFACE_SETUP.md](./HUGGINGFACE_SETUP.md)

**For RAG system explanation:** See [RAG_FLOW_EXPLANATION.md](./RAG_FLOW_EXPLANATION.md)

---

## 📊 Monitoring Stack (Grafana + Loki)

The docker-compose includes a complete monitoring stack for log aggregation and visualization.

### Services Included:

| Service      | Image                  | Port | Purpose                     |
| ------------ | ---------------------- | ---- | --------------------------- |
| **Loki**     | grafana/loki:2.9.0     | 3100 | Log aggregation and storage |
| **Promtail** | grafana/promtail:2.9.0 | -    | Log collection from Docker  |
| **Grafana**  | grafana/grafana:10.1.0 | 3000 | Log visualization dashboard |

### Quick Access:

```
Grafana Dashboard: http://localhost:3000/
Default Login:     admin / admin
```

### What It Does:

1. **Promtail** watches Docker logs (all containers)
2. **Promtail** extracts MDC fields (traceId, userId)
3. **Promtail** ships logs to **Loki**
4. **Loki** stores and indexes logs
5. **Grafana** provides web UI to query and visualize

### Configuration Files:

**loki-config.yml** (root directory)

- Storage configuration (filesystem)
- Schema config with TSDB
- Query cache settings

**promtail-config.yml** (root directory)

- Docker service discovery
- Log pipeline with regex
- MDC field extraction (traceId, userId, level)

### Example Queries in Grafana:

```logql
# All app logs
{container="ragchat-app"}

# Track specific request
{container="ragchat-app"} |= "traceId=abc-123-def"

# User activity
{container="ragchat-app"} |= "userId=demo-user"

# Only errors
{container="ragchat-app"} |= "ERROR"

# RAG operations
{container="ragchat-app"} |= "Processing RAG query"
```

### MDC (Mapped Diagnostic Context):

Every log automatically includes:

- **traceId:** Correlation ID to track request lifecycle
- **userId:** User identification for audit trails

**Example log:**

```
2025-10-03 11:03:08.127 INFO c.ragchat.config.RequestLoggingFilter
  - Incoming request: POST /api/v1/chat from 172.18.0.1
  - traceId=fc9fe146-9548-4390-995d-dc1cb734be1c
  - userId=demo-user
```

### First-Time Setup:

See complete guide: **[docs/GRAFANA_SETUP.md](./GRAFANA_SETUP.md)**

1. Start services: `docker-compose up -d`
2. Open Grafana: http://localhost:3000
3. Login: admin/admin
4. Add Loki data source: `http://loki:3100`
5. Start querying logs!

### Troubleshooting:

**No data in Grafana:**

```bash
# Check services
docker-compose ps loki promtail grafana

# Check Promtail logs
docker-compose logs promtail

# Restart monitoring stack
docker-compose restart loki promtail grafana
```

**Can't login:**

- Default: admin/admin
- Reset: `docker-compose restart grafana`

---

**For detailed usage and demo guide:** See [GRAFANA_SETUP.md](./GRAFANA_SETUP.md)
