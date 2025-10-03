# API Examples

Complete guide with cURL examples for all API endpoints.

## Table of Contents

- [Authentication](#authentication)
- [Session Management](#session-management)
- [Message Management](#message-management)
- [Error Responses](#error-responses)

---

## Authentication

All API endpoints (except health and swagger) require an API key in the `X-API-Key` header.

```bash
# Set your API key
export API_KEY="dev-frontend-key-12345"
```

---

## Session Management

### 1. Create a Session

**Request:**

```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "sessionName": "My First Chat Session"
  }'
```

**Response (201 Created):**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user123",
  "sessionName": "My First Chat Session",
  "isFavorite": false,
  "messageCount": 0,
  "createdAt": "2025-10-02T00:30:00Z",
  "updatedAt": "2025-10-02T00:30:00Z"
}
```

---

### 2. List User Sessions

**Request (with pagination and filters):**

```bash
curl "http://localhost:8080/api/v1/sessions?userId=user123&page=0&size=20&sortBy=createdAt&sortDir=DESC" \
  -H "X-API-Key: $API_KEY"
```

**With search:**

```bash
curl "http://localhost:8080/api/v1/sessions?userId=user123&search=chat&favorite=true" \
  -H "X-API-Key: $API_KEY"
```

**Response (200 OK):**

```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "userId": "user123",
      "sessionName": "My First Chat Session",
      "isFavorite": false,
      "messageCount": 5,
      "createdAt": "2025-10-02T00:30:00Z",
      "updatedAt": "2025-10-02T00:35:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "offset": 0
  },
  "totalElements": 1,
  "totalPages": 1,
  "last": true,
  "first": true,
  "size": 20,
  "number": 0
}
```

---

### 3. Get Session by ID

**Request:**

```bash
export SESSION_ID="550e8400-e29b-41d4-a716-446655440000"

curl "http://localhost:8080/api/v1/sessions/$SESSION_ID?userId=user123" \
  -H "X-API-Key: $API_KEY"
```

**Response (200 OK):**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user123",
  "sessionName": "My First Chat Session",
  "isFavorite": false,
  "messageCount": 5,
  "createdAt": "2025-10-02T00:30:00Z",
  "updatedAt": "2025-10-02T00:35:00Z"
}
```

---

### 4. Rename Session

**Request:**

```bash
curl -X PUT "http://localhost:8080/api/v1/sessions/$SESSION_ID/rename?userId=user123" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "sessionName": "Updated Session Name"
  }'
```

**Response (200 OK):**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user123",
  "sessionName": "Updated Session Name",
  "isFavorite": false,
  "messageCount": 5,
  "createdAt": "2025-10-02T00:30:00Z",
  "updatedAt": "2025-10-02T00:40:00Z"
}
```

---

### 5. Set Favorite Status

**Request:**

```bash
curl -X PUT "http://localhost:8080/api/v1/sessions/$SESSION_ID/favorite?userId=user123" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "isFavorite": true
  }'
```

**Response (200 OK):**

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user123",
  "sessionName": "Updated Session Name",
  "isFavorite": true,
  "messageCount": 5,
  "createdAt": "2025-10-02T00:30:00Z",
  "updatedAt": "2025-10-02T00:41:00Z"
}
```

---

### 6. Soft Delete Session

**Request:**

```bash
curl -X DELETE "http://localhost:8080/api/v1/sessions/$SESSION_ID?userId=user123" \
  -H "X-API-Key: $API_KEY"
```

**Response:** `204 No Content`

---

### 7. Hard Delete Session (Permanent)

**Request:**

```bash
curl -X DELETE "http://localhost:8080/api/v1/sessions/$SESSION_ID/permanent?userId=user123" \
  -H "X-API-Key: $API_KEY"
```

**Response:** `204 No Content`

**⚠️ Warning:** This permanently deletes the session and all its messages!

---

## Message Management

### 1. Add a Message

**Request (User message):**

```bash
curl -X POST "http://localhost:8080/api/v1/sessions/$SESSION_ID/messages?userId=user123" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "USER",
    "content": "What is the weather like today?",
    "retrievedContext": {
      "source": "weather_api",
      "location": "New York",
      "timestamp": "2025-10-02T10:00:00Z"
    }
  }'
```

**Request (Assistant response):**

```bash
curl -X POST "http://localhost:8080/api/v1/sessions/$SESSION_ID/messages?userId=user123" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "ASSISTANT",
    "content": "The weather in New York is sunny with a high of 75°F.",
    "retrievedContext": {
      "source": "weather_api",
      "confidence": 0.95,
      "data": {
        "temperature": 75,
        "condition": "sunny",
        "humidity": 60
      }
    }
  }'
```

**Response (201 Created):**

```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "sessionId": "550e8400-e29b-41d4-a716-446655440000",
  "sender": "ASSISTANT",
  "content": "The weather in New York is sunny with a high of 75°F.",
  "retrievedContext": {
    "source": "weather_api",
    "confidence": 0.95,
    "data": {
      "temperature": 75,
      "condition": "sunny",
      "humidity": 60
    }
  },
  "createdAt": "2025-10-02T00:45:00Z"
}
```

---

### 2. Get Message History

**Request (oldest first - default):**

```bash
curl "http://localhost:8080/api/v1/sessions/$SESSION_ID/messages?userId=user123&page=0&size=20&sortDir=ASC" \
  -H "X-API-Key: $API_KEY"
```

**Request (newest first):**

```bash
curl "http://localhost:8080/api/v1/sessions/$SESSION_ID/messages?userId=user123&sortDir=DESC" \
  -H "X-API-Key: $API_KEY"
```

**Response (200 OK):**

```json
{
  "content": [
    {
      "id": "660e8400-e29b-41d4-a716-446655440001",
      "sessionId": "550e8400-e29b-41d4-a716-446655440000",
      "sender": "USER",
      "content": "What is the weather like today?",
      "retrievedContext": {
        "source": "weather_api",
        "location": "New York"
      },
      "createdAt": "2025-10-02T00:44:00Z"
    },
    {
      "id": "660e8400-e29b-41d4-a716-446655440002",
      "sessionId": "550e8400-e29b-41d4-a716-446655440000",
      "sender": "ASSISTANT",
      "content": "The weather in New York is sunny with a high of 75°F.",
      "retrievedContext": {
        "source": "weather_api",
        "confidence": 0.95
      },
      "createdAt": "2025-10-02T00:45:00Z"
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

---

## Error Responses

### Standard Error Format

All errors follow this format:

```json
{
  "timestamp": "2025-10-02T00:50:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Session not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/v1/sessions/550e8400-e29b-41d4-a716-446655440000",
  "traceId": "abc-123-def-456"
}
```

### HTTP Status Codes

| Code | Status                | Description                       |
| ---- | --------------------- | --------------------------------- |
| 200  | OK                    | Request successful (GET, PUT)     |
| 201  | Created               | Resource created (POST)           |
| 204  | No Content            | Resource deleted (DELETE)         |
| 400  | Bad Request           | Validation error or invalid data  |
| 401  | Unauthorized          | Missing or invalid API key        |
| 403  | Forbidden             | Not authorized to access resource |
| 404  | Not Found             | Resource not found                |
| 429  | Too Many Requests     | Rate limit exceeded               |
| 500  | Internal Server Error | Server error                      |

### Example Error Scenarios

**1. Missing API Key (403 Forbidden):**

```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123","sessionName":"Test"}'
```

**Response:**

```json
{
  "timestamp": "2025-10-02T00:50:00Z",
  "status": 403,
  "error": "Forbidden",
  "message": "Access Denied",
  "path": "/api/v1/sessions"
}
```

**2. Invalid API Key (403 Forbidden):**

```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "X-API-Key: invalid-key" \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123","sessionName":"Test"}'
```

**3. Validation Error (400 Bad Request):**

```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "",
    "sessionName": ""
  }'
```

**Response:**

```json
{
  "timestamp": "2025-10-02T00:50:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/v1/sessions",
  "traceId": "abc-123",
  "validationErrors": {
    "userId": "User ID is required",
    "sessionName": "Session name is required"
  }
}
```

**4. Resource Not Found (404):**

```bash
curl "http://localhost:8080/api/v1/sessions/00000000-0000-0000-0000-000000000000?userId=user123" \
  -H "X-API-Key: $API_KEY"
```

**Response:**

```json
{
  "timestamp": "2025-10-02T00:50:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Session not found with id: 00000000-0000-0000-0000-000000000000",
  "path": "/api/v1/sessions/00000000-0000-0000-0000-000000000000",
  "traceId": "def-456"
}
```

**5. Rate Limit Exceeded (429):**

```bash
# Make too many requests
for i in {1..200}; do
  curl -X POST http://localhost:8080/api/v1/sessions \
    -H "X-API-Key: $API_KEY" \
    -H "Content-Type: application/json" \
    -d '{"userId":"user123","sessionName":"Session '$i'"}'
done
```

**Response:**

```json
{
  "timestamp": "2025-10-02T00:51:00Z",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Please try again later.",
  "path": "/api/v1/sessions"
}
```

**Headers:**

```
Retry-After: 60
X-RateLimit-Remaining: 0
```

**6. Unauthorized Access (403):**

```bash
# User trying to access another user's session
curl "http://localhost:8080/api/v1/sessions/$SESSION_ID?userId=differentUser" \
  -H "X-API-Key: $API_KEY"
```

**Response:**

```json
{
  "timestamp": "2025-10-02T00:52:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Session not found with id: 550e8400-e29b-41d4-a716-446655440000",
  "path": "/api/v1/sessions/550e8400-e29b-41d4-a716-446655440000",
  "traceId": "ghi-789"
}
```

---

## Complete Workflow Example

```bash
#!/bin/bash

# Set variables
API_KEY="dev-frontend-key-12345"
USER_ID="user123"
BASE_URL="http://localhost:8080"

# 1. Create a session
echo "Creating session..."
SESSION_RESPONSE=$(curl -s -X POST "$BASE_URL/api/v1/sessions" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": \"$USER_ID\",
    \"sessionName\": \"Weather Chat Session\"
  }")

SESSION_ID=$(echo $SESSION_RESPONSE | jq -r '.id')
echo "Session created: $SESSION_ID"

# 2. Add user message
echo "Adding user message..."
curl -s -X POST "$BASE_URL/api/v1/sessions/$SESSION_ID/messages?userId=$USER_ID" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "USER",
    "content": "What is the weather like?"
  }' | jq '.'

# 3. Add assistant response
echo "Adding assistant message..."
curl -s -X POST "$BASE_URL/api/v1/sessions/$SESSION_ID/messages?userId=$USER_ID" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "ASSISTANT",
    "content": "The weather is sunny!",
    "retrievedContext": {
      "source": "weather_api",
      "confidence": 0.95
    }
  }' | jq '.'

# 4. Get message history
echo "Fetching message history..."
curl -s "$BASE_URL/api/v1/sessions/$SESSION_ID/messages?userId=$USER_ID" \
  -H "X-API-Key: $API_KEY" | jq '.content'

# 5. Mark as favorite
echo "Marking as favorite..."
curl -s -X PUT "$BASE_URL/api/v1/sessions/$SESSION_ID/favorite?userId=$USER_ID" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "isFavorite": true
  }' | jq '.'

# 6. List all sessions
echo "Listing all sessions..."
curl -s "$BASE_URL/api/v1/sessions?userId=$USER_ID" \
  -H "X-API-Key: $API_KEY" | jq '.content'

echo "Workflow complete!"
```

---

## Advanced Examples

### Pagination

```bash
# First page (20 items)
curl "http://localhost:8080/api/v1/sessions?userId=user123&page=0&size=20" \
  -H "X-API-Key: $API_KEY"

# Second page
curl "http://localhost:8080/api/v1/sessions?userId=user123&page=1&size=20" \
  -H "X-API-Key: $API_KEY"

# Custom page size (max 100)
curl "http://localhost:8080/api/v1/sessions?userId=user123&page=0&size=50" \
  -H "X-API-Key: $API_KEY"
```

### Filtering & Sorting

```bash
# Only favorites
curl "http://localhost:8080/api/v1/sessions?userId=user123&favorite=true" \
  -H "X-API-Key: $API_KEY"

# Search by name
curl "http://localhost:8080/api/v1/sessions?userId=user123&search=weather" \
  -H "X-API-Key: $API_KEY"

# Sort by createdAt ascending
curl "http://localhost:8080/api/v1/sessions?userId=user123&sortBy=createdAt&sortDir=ASC" \
  -H "X-API-Key: $API_KEY"

# Combine filters
curl "http://localhost:8080/api/v1/sessions?userId=user123&favorite=true&search=chat&sortDir=DESC" \
  -H "X-API-Key: $API_KEY"
```

### Large Context Storage

```bash
# Store message with complex RAG context
curl -X POST "http://localhost:8080/api/v1/sessions/$SESSION_ID/messages?userId=user123" \
  -H "X-API-Key: $API_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "sender": "ASSISTANT",
    "content": "Based on the retrieved documents...",
    "retrievedContext": {
      "source": "vector_db",
      "query": "machine learning basics",
      "documents": [
        {
          "id": "doc1",
          "title": "Introduction to ML",
          "snippet": "Machine learning is...",
          "score": 0.95
        },
        {
          "id": "doc2",
          "title": "Neural Networks",
          "snippet": "Neural networks are...",
          "score": 0.87
        }
      ],
      "totalRetrieved": 5,
      "confidence": 0.91
    }
  }'
```

---

## Rate Limiting

### Check Rate Limit Headers

```bash
curl -i "http://localhost:8080/api/v1/sessions?userId=user123" \
  -H "X-API-Key: $API_KEY"
```

**Response Headers:**

```
HTTP/1.1 200 OK
X-Trace-Id: abc-123-def
X-RateLimit-Remaining: 95
Content-Type: application/json
```

---

## Health & Monitoring

### Health Check

```bash
curl http://localhost:8080/actuator/health
```

### Application Info

```bash
curl http://localhost:8080/actuator/info
```

### Metrics

```bash
# All metrics
curl http://localhost:8080/actuator/metrics

# Specific metric
curl http://localhost:8080/actuator/metrics/http.server.requests
```

---

## Testing with Different API Keys

```bash
# Frontend application (100 req/min)
export FRONTEND_KEY="frontend-api-key"
curl -H "X-API-Key: $FRONTEND_KEY" ...

# Mobile application (50 req/min)
export MOBILE_KEY="mobile-api-key"
curl -H "X-API-Key: $MOBILE_KEY" ...

# Admin dashboard (200 req/min)
export ADMIN_KEY="admin-api-key"
curl -H "X-API-Key: $ADMIN_KEY" ...
```

---

## Postman Collection

Import this collection into Postman for easy testing:

**Base URL:** `http://localhost:8080`

**Global Variables:**

- `API_KEY`: Your API key
- `USER_ID`: Test user ID (e.g., "user123")
- `SESSION_ID`: Will be set after creating a session

**Pre-request Script (for all requests):**

```javascript
pm.request.headers.add({
  key: "X-API-Key",
  value: pm.environment.get("API_KEY"),
});
```

---

**For more information, see the [Swagger UI](http://localhost:8080/swagger-ui.html) when the application is running.**

---

## 📚 RAG Document Management

### Upload Document with Auto-Embedding

**Endpoint:** `POST /api/v1/documents`

**Description:** Uploads a document, automatically chunks it, and generates vector embeddings for semantic search.

**Request:**
```bash
curl -X POST "http://localhost:8080/api/v1/documents?userId=user123" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Introduction to Machine Learning",
    "content": "Machine learning is a subset of artificial intelligence that enables computers to learn from data without being explicitly programmed. ML algorithms build models based on sample data to make predictions and decisions.",
    "source": "educational",
    "fileName": "ml_intro.txt",
    "userId": "user123"
  }'
```

**Response:** `201 Created`
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "Introduction to Machine Learning",
  "content": "Machine learning is a subset of artificial...",
  "source": "educational",
  "fileName": "ml_intro.txt",
  "fileType": null,
  "fileSize": null,
  "metadata": null,
  "userId": "user123",
  "isActive": true,
  "chunkCount": 0,
  "createdAt": "2025-10-03T10:00:00Z",
  "updatedAt": "2025-10-03T10:00:00Z",
  "createdBy": "user123"
}
```

**What Happens:**
1. ✅ Document saved to database
2. ✅ Text chunked (500 chars/chunk, 50 char overlap)
3. ✅ Embeddings generated (384-dim vectors via HuggingFace)
4. ✅ Chunks + embeddings stored in vector DB

**Time:** 1-8 seconds (depending on document size)

---

### List Documents

**Endpoint:** `GET /api/v1/documents`

**Request:**
```bash
curl -X GET "http://localhost:8080/api/v1/documents?page=0&size=10&userId=user123" \
  -H "X-API-KEY: dev-frontend-key-12345"
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "title": "Introduction to Machine Learning",
      "chunkCount": 3,
      "userId": "user123",
      "createdAt": "2025-10-03T10:00:00Z"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

---

### Get Document Chunks (with Embeddings)

**Endpoint:** `GET /api/v1/documents/{documentId}/chunks`

**Request:**
```bash
curl -X GET "http://localhost:8080/api/v1/documents/550e8400-e29b-41d4-a716-446655440000/chunks?userId=user123" \
  -H "X-API-KEY: dev-frontend-key-12345"
```

**Response:** `200 OK`
```json
[
  {
    "id": "chunk-001",
    "documentId": "550e8400-e29b-41d4-a716-446655440000",
    "chunkText": "Machine learning is a subset of artificial intelligence...",
    "chunkIndex": 0,
    "startChar": 0,
    "endChar": 150,
    "tokenCount": 38,
    "hasEmbedding": true,
    "metadata": null,
    "createdAt": "2025-10-03T10:00:00Z"
  }
]
```

**Note:** Embedding vectors (384-dim arrays) are not shown in response for performance reasons.

---

## 🤖 RAG Chat (AI-Powered Q&A)

### Send Chat Message with RAG

**Endpoint:** `POST /api/v1/chat`

**Description:** Send a question and get an AI-generated answer based on your knowledge base. The system:
1. Embeds your question
2. Searches vector DB for relevant chunks
3. Builds context from retrieved docs
4. Generates AI response with LLM
5. Returns answer + source attribution

**Request (New Conversation):**
```bash
curl -X POST "http://localhost:8080/api/v1/chat" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "message": "What is machine learning?",
    "sessionName": "ML Discussion"
  }'
```

**Request (Continue Existing Conversation):**
```bash
curl -X POST "http://localhost:8080/api/v1/chat" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "sessionId": "abc-123-def-456",
    "message": "Can you tell me more about supervised learning?"
  }'
```

**Response:** `200 OK`
```json
{
  "sessionId": "abc-123-def-456",
  "messageId": "msg-789-xyz",
  "response": "Machine learning is a branch of artificial intelligence that enables computers to learn from data without being explicitly programmed. ML algorithms build models based on sample data, known as training data, to make predictions or decisions. The system improves its performance over time through experience and pattern recognition in large datasets.",
  "sources": [
    {
      "documentId": "550e8400-e29b-41d4-a716-446655440000",
      "title": "Introduction to Machine Learning",
      "snippet": "Machine learning is a subset of artificial intelligence that enables computers to learn from data without being explicitly programmed...",
      "relevanceScore": 0.89,
      "chunkIndex": 0
    },
    {
      "documentId": "660e8400-e29b-41d4-a716-446655440001",
      "title": "AI Fundamentals",
      "snippet": "ML algorithms build models based on sample data to make predictions and decisions...",
      "relevanceScore": 0.82,
      "chunkIndex": 1
    },
    {
      "documentId": "770e8400-e29b-41d4-a716-446655440002",
      "title": "Data Science Basics",
      "snippet": "Machine learning models identify patterns in large datasets...",
      "relevanceScore": 0.76,
      "chunkIndex": 0
    }
  ],
  "retrievalMetadata": {
    "chunksRetrieved": 3,
    "averageScore": 0.82,
    "retrievalTimeMs": 4354,
    "generationTimeMs": 547,
    "totalTimeMs": 4901
  }
}
```

**Response (Free Tier - Fallback):**
```json
{
  "sessionId": "abc-123-def-456",
  "messageId": "msg-789-xyz",
  "response": "Based on the provided context: You are a helpful AI assistant. Answer the user's question based on the following context from the knowledge base... [AI model unavailable on free tier - this is a demonstration response showing RAG retrieval works. For full AI responses, use a paid HuggingFace tier or local LLM]",
  "sources": [
    {
      "documentId": "550e8400-e29b-41d4-a716-446655440000",
      "title": "Introduction to Machine Learning",
      "snippet": "Machine learning is a subset of artificial intelligence...",
      "relevanceScore": 0.89,
      "chunkIndex": 0
    }
  ],
  "retrievalMetadata": {
    "chunksRetrieved": 3,
    "averageScore": 0.82,
    "retrievalTimeMs": 4354,
    "generationTimeMs": 420,
    "totalTimeMs": 4774
  }
}
```

**Key Points:**
- ✅ `sources` array shows RAG retrieval worked!
- ✅ `relevanceScore` indicates quality of match (0.7+ is good)
- ✅ `retrievalMetadata` shows performance metrics
- ⚠️ Fallback response on free tier (LLM limitation only)

**Time:** ~5 seconds (4s retrieval + 0.5s generation)

---

## 📊 Understanding RAG Response

### Response Fields Explained:

| Field | Type | Description |
|-------|------|-------------|
| `sessionId` | UUID | Chat session identifier (for continuing conversation) |
| `messageId` | UUID | ASSISTANT message ID (stored in database) |
| `response` | string | AI-generated answer (or fallback) |
| `sources` | array | Documents used to generate answer |
| `sources[].documentId` | UUID | Source document ID |
| `sources[].title` | string | Source document title |
| `sources[].snippet` | string | Relevant text excerpt (max 200 chars) |
| `sources[].relevanceScore` | float | Similarity score (0.0-1.0, higher = better) |
| `sources[].chunkIndex` | int | Which chunk from the document |
| `retrievalMetadata` | object | Performance metrics |
| `retrievalMetadata.chunksRetrieved` | int | Number of chunks found |
| `retrievalMetadata.averageScore` | float | Average relevance of all chunks |
| `retrievalMetadata.retrievalTimeMs` | int | Vector search time (milliseconds) |
| `retrievalMetadata.generationTimeMs` | int | LLM generation time (milliseconds) |
| `retrievalMetadata.totalTimeMs` | int | Total response time (milliseconds) |

### Relevance Score Interpretation:

| Score Range | Quality | Action |
|-------------|---------|--------|
| **0.8 - 1.0** | Excellent match | Perfect! Use with confidence |
| **0.6 - 0.8** | Good match | Reliable, may need slight context |
| **0.4 - 0.6** | Moderate match | Use with caution |
| **< 0.4** | Poor match | Consider adding more docs |

---

## 🔄 Complete RAG Workflow Example

### Step 1: Upload Knowledge Base Documents

```bash
# Upload document 1
curl -X POST "http://localhost:8080/api/v1/documents?userId=user123" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{"title":"ML Basics","content":"Machine learning enables computers to learn from data...","userId":"user123"}'

# Upload document 2
curl -X POST "http://localhost:8080/api/v1/documents?userId=user123" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{"title":"AI Guide","content":"Artificial intelligence is the simulation of human intelligence...","userId":"user123"}'
```

### Step 2: Ask Questions

```bash
# Question 1
curl -X POST "http://localhost:8080/api/v1/chat" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123","message":"What is machine learning?"}'

# Save sessionId from response: "abc-123-def"

# Question 2 (same session)
curl -X POST "http://localhost:8080/api/v1/chat" \
  -H "X-API-KEY: dev-frontend-key-12345" \
  -H "Content-Type: application/json" \
  -d '{"userId":"user123","sessionId":"abc-123-def","message":"How is it different from AI?"}'
```

### Step 3: View Conversation History

```bash
curl -X GET "http://localhost:8080/api/v1/sessions/abc-123-def/messages?userId=user123" \
  -H "X-API-KEY: dev-frontend-key-12345"
```

**Result:** Complete conversation with sources tracked in `retrieved_context` JSONB field.

---

## 🎯 Best Practices

### 1. Document Upload:
- ✅ Upload documents before asking questions
- ✅ Use descriptive titles
- ✅ Keep content well-formatted
- ✅ Break very large docs into smaller pieces

### 2. RAG Queries:
- ✅ Ask specific questions
- ✅ Check `sources` array for relevance
- ✅ Use `sessionId` to continue conversations
- ✅ Monitor `retrievalMetadata` for performance

### 3. Error Handling:
- ✅ Handle fallback responses gracefully
- ✅ Check status codes (200, 201, 404, 500)
- ✅ Parse `sources` array even if fallback
- ✅ Log `retrievalMetadata` for debugging

---

## 🐛 Troubleshooting

### "0 sources returned"
- ❌ No documents uploaded yet
- ❌ Documents not relevant to query
- **Fix:** Upload more documents or rephrase question

### "Fallback response"
- ⚠️ HuggingFace free tier limitation
- ✅ RAG retrieval still worked (check `sources`)
- **Fix:** Upgrade to Pro tier or use local LLM

### "relevanceScore < 0.5"
- ⚠️ Documents don't match query well
- **Fix:** Upload more relevant documents or tune chunk size

---

**For more information:**
- [RAG_FLOW_EXPLANATION.md](./RAG_FLOW_EXPLANATION.md) - How RAG works
- [HUGGINGFACE_SETUP.md](./HUGGINGFACE_SETUP.md) - API setup guide
- [DOCKER.md](./DOCKER.md) - Environment configuration
