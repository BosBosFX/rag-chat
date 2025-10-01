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
