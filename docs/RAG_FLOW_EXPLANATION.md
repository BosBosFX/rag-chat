# 🔄 RAG Chat System - Complete Flow Explanation

## 📐 System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         COMPLETE RAG SYSTEM                             │
└─────────────────────────────────────────────────────────────────────────┘

┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│   Frontend   │         │  RAG Engine  │         │  Your API    │
│  (Web/Mobile)│   ───>  │  (ChatGPT +  │   ───>  │ (This Service)│
│              │         │  Vector DB)  │         │              │
└──────────────┘         └──────────────┘         └──────────────┘
       │                        │                         │
       │                        │                         │
       └────────────────────────┴─────────────────────────┘
                                │
                         ┌──────▼───────┐
                         │  PostgreSQL  │
                         │   Database   │
                         └──────────────┘
```

---

## 🎯 What This Microservice Does

**This microservice is STORAGE ONLY** - it does NOT:

- ❌ Generate AI responses
- ❌ Perform RAG (Retrieval-Augmented Generation)
- ❌ Search vector databases
- ❌ Process user queries

**It ONLY:**

- ✅ Stores chat sessions
- ✅ Stores messages (both USER and ASSISTANT)
- ✅ Stores RAG context metadata (what was retrieved)
- ✅ Provides APIs to retrieve chat history
- ✅ Manages user sessions (rename, favorite, delete)

---

## 🔄 Complete Conversation Flow

### Step-by-Step: User Asks "What is the weather like?"

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ STEP 1: User Opens Chat (First Time)                                       │
└─────────────────────────────────────────────────────────────────────────────┘

[Frontend] ──────> [Your API]
           POST /api/v1/sessions
           {
             "userId": "user123",
             "sessionName": "Weather Chat"
           }

[Your API] ──────> [PostgreSQL]
           INSERT INTO chat_sessions (id, user_id, session_name, ...)
           VALUES ('uuid-abc-123', 'user123', 'Weather Chat', ...)

[Your API] ──────> [Frontend]
           RESPONSE:
           {
             "id": "uuid-abc-123",
             "userId": "user123",
             "sessionName": "Weather Chat",
             "messageCount": 0
           }

┌─────────────────────────────────────────────────────────────────────────────┐
│ STEP 2: User Types "What is the weather like?"                             │
└─────────────────────────────────────────────────────────────────────────────┘

[Frontend] ──────> [Your API]
           POST /api/v1/sessions/uuid-abc-123/messages?userId=user123
           {
             "sender": "USER",
             "content": "What is the weather like?",
             "retrievedContext": null  // No context for user messages
           }

[Your API] ──────> [PostgreSQL]
           INSERT INTO chat_messages (id, session_id, sender, content, ...)
           VALUES ('msg-001', 'uuid-abc-123', 'USER', 'What is...', null)

[Your API] ──────> [Frontend]
           RESPONSE: Message saved with ID msg-001

┌─────────────────────────────────────────────────────────────────────────────┐
│ STEP 3: Frontend Sends Query to RAG Engine (OpenAI/LangChain/etc.)        │
│         ⚠️ THIS HAPPENS IN YOUR FRONTEND OR SEPARATE AI SERVICE!           │
└─────────────────────────────────────────────────────────────────────────────┘

[Frontend] ──────> [RAG Engine / Vector DB]
           QUERY: "What is the weather like?"

[RAG Engine]:
  1. Converts query to embedding
  2. Searches vector database for relevant documents
  3. Retrieves top 3 documents:
     - "Weather forecast: sunny, 75°F"
     - "Current conditions: clear sky"
     - "Humidity: 60%"
  4. Sends to ChatGPT with context
  5. ChatGPT generates response

[RAG Engine] ──────> [Frontend]
           RESPONSE:
           {
             "answer": "The weather is sunny with a high of 75°F.",
             "sources": [
               {
                 "source": "weather_api",
                 "confidence": 0.95,
                 "data": {
                   "temperature": 75,
                   "condition": "sunny",
                   "humidity": 60
                 }
               }
             ]
           }

┌─────────────────────────────────────────────────────────────────────────────┐
│ STEP 4: Frontend Stores ASSISTANT Response in Your API                     │
└─────────────────────────────────────────────────────────────────────────────┘

[Frontend] ──────> [Your API]
           POST /api/v1/sessions/uuid-abc-123/messages?userId=user123
           {
             "sender": "ASSISTANT",
             "content": "The weather is sunny with a high of 75°F.",
             "retrievedContext": {
               "source": "weather_api",
               "confidence": 0.95,
               "data": {
                 "temperature": 75,
                 "condition": "sunny",
                 "humidity": 60
               }
             }
           }

[Your API] ──────> [PostgreSQL]
           INSERT INTO chat_messages
           (id, session_id, sender, content, retrieved_context, ...)
           VALUES
           ('msg-002', 'uuid-abc-123', 'ASSISTANT', 'The weather...',
            '{"source":"weather_api","confidence":0.95,...}'::jsonb)

[Your API] ──────> [Frontend]
           RESPONSE: Message saved with ID msg-002

┌─────────────────────────────────────────────────────────────────────────────┐
│ STEP 5: User Navigates Away and Comes Back Later                           │
└─────────────────────────────────────────────────────────────────────────────┘

[Frontend] ──────> [Your API]
           GET /api/v1/sessions/uuid-abc-123/messages?userId=user123

[Your API] ──────> [PostgreSQL]
           SELECT * FROM chat_messages
           WHERE session_id = 'uuid-abc-123'
           ORDER BY created_at ASC

[Your API] ──────> [Frontend]
           RESPONSE:
           {
             "content": [
               {
                 "id": "msg-001",
                 "sender": "USER",
                 "content": "What is the weather like?",
                 "retrievedContext": null,
                 "createdAt": "2025-10-02T10:00:00Z"
               },
               {
                 "id": "msg-002",
                 "sender": "ASSISTANT",
                 "content": "The weather is sunny with a high of 75°F.",
                 "retrievedContext": {
                   "source": "weather_api",
                   "confidence": 0.95,
                   "data": {...}
                 },
                 "createdAt": "2025-10-02T10:00:05Z"
               }
             ]
           }

[Frontend] displays the full conversation history!
```

---

## 📊 Data Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       TYPICAL CHAT EXCHANGE                                 │
└─────────────────────────────────────────────────────────────────────────────┘

USER MESSAGE:
┌──────────────┐
│  "What is    │
│  the weather │
│  like?"      │
└──────┬───────┘
       │
       ▼
┌──────────────────────────────────┐
│  Your Storage API                │
│  ─────────────────────           │
│  sender: USER                    │
│  content: "What is the..."       │
│  retrievedContext: null          │ ◄── USER messages typically have no context
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│  PostgreSQL Database             │
│  chat_messages table             │
└──────────────────────────────────┘

MEANWHILE (in your frontend or AI service):
┌──────────────────────────────────┐
│  RAG Engine                      │
│  ─────────                       │
│  1. Vectorize query              │
│  2. Search knowledge base        │
│  3. Find relevant docs           │
│  4. Send to ChatGPT              │
│  5. Get AI response              │
└──────┬───────────────────────────┘
       │
       │ Returns:
       │ - AI answer
       │ - Sources used
       │ - Confidence scores
       │
       ▼
ASSISTANT MESSAGE:
┌──────────────────────────────────┐
│  Your Storage API                │
│  ─────────────────────           │
│  sender: ASSISTANT               │
│  content: "The weather is..."    │
│  retrievedContext: {             │
│    "source": "weather_api",      │ ◄── ASSISTANT messages store RAG metadata
│    "confidence": 0.95,           │
│    "data": {...}                 │
│  }                               │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│  PostgreSQL Database             │
│  chat_messages table             │
│  (JSONB column stores context)   │
└──────────────────────────────────┘
```

---

## 🗂️ Database Structure

### `chat_sessions` Table

```sql
CREATE TABLE chat_sessions (
    id              UUID PRIMARY KEY,
    user_id         VARCHAR(255) NOT NULL,
    session_name    VARCHAR(255) NOT NULL,
    is_favorite     BOOLEAN DEFAULT FALSE,
    is_deleted      BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL
);
```

**Example Row:**

```
id:           550e8400-e29b-41d4-a716-446655440000
user_id:      user123
session_name: Weather Chat
is_favorite:  false
is_deleted:   false
created_at:   2025-10-02 10:00:00
updated_at:   2025-10-02 10:00:00
```

### `chat_messages` Table

```sql
CREATE TABLE chat_messages (
    id                  UUID PRIMARY KEY,
    session_id          UUID NOT NULL REFERENCES chat_sessions(id),
    sender              VARCHAR(20) NOT NULL,  -- 'USER' or 'ASSISTANT'
    content             TEXT NOT NULL,
    retrieved_context   JSONB,                 -- Stores RAG metadata
    created_at          TIMESTAMP NOT NULL
);
```

**Example Rows:**

**Row 1 (USER message):**

```json
{
  "id": "msg-001",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "sender": "USER",
  "content": "What is the weather like?",
  "retrieved_context": null,
  "created_at": "2025-10-02T10:00:00Z"
}
```

**Row 2 (ASSISTANT message):**

```json
{
  "id": "msg-002",
  "session_id": "550e8400-e29b-41d4-a716-446655440000",
  "sender": "ASSISTANT",
  "content": "The weather is sunny with a high of 75°F.",
  "retrieved_context": {
    "source": "weather_api",
    "confidence": 0.95,
    "query": "weather forecast",
    "documents": [
      {
        "id": "doc1",
        "title": "Current Weather",
        "snippet": "Sunny, 75°F",
        "score": 0.95
      }
    ],
    "totalRetrieved": 3,
    "timestamp": "2025-10-02T10:00:03Z"
  },
  "created_at": "2025-10-02T10:00:05Z"
}
```

---

## 🎭 The `retrievedContext` Field Explained

### What is `retrievedContext`?

The `retrievedContext` is a **flexible JSONB field** that stores **metadata about what information the RAG system retrieved** to generate the assistant's response.

### Why JSONB?

Because **every RAG system is different**:

- Some use OpenAI + Pinecone
- Some use LangChain + FAISS
- Some use custom vector databases
- Each has different metadata structures

**JSONB allows ANY structure** - you decide what to store!

### Common Use Cases:

#### 1️⃣ **Simple Source Tracking**

```json
{
  "retrievedContext": {
    "source": "wikipedia",
    "confidence": 0.87
  }
}
```

#### 2️⃣ **Document References**

```json
{
  "retrievedContext": {
    "source": "vector_db",
    "query": "machine learning basics",
    "documents": [
      {
        "id": "doc123",
        "title": "Introduction to ML",
        "snippet": "Machine learning is...",
        "score": 0.95,
        "url": "https://docs.example.com/ml-intro"
      }
    ]
  }
}
```

#### 3️⃣ **API Data**

```json
{
  "retrievedContext": {
    "source": "weather_api",
    "endpoint": "https://api.weather.com/current",
    "timestamp": "2025-10-02T10:00:00Z",
    "data": {
      "temperature": 75,
      "condition": "sunny",
      "location": "New York"
    }
  }
}
```

#### 4️⃣ **Multi-Source RAG**

```json
{
  "retrievedContext": {
    "sources": [
      {
        "type": "vector_db",
        "documents": [...],
        "confidence": 0.92
      },
      {
        "type": "api",
        "endpoint": "weather_api",
        "data": {...}
      }
    ],
    "combinedConfidence": 0.89
  }
}
```

---

## 💡 Practical Integration Example

### Frontend React Component (Pseudo-code)

```javascript
// 1. User sends message
async function handleUserMessage(message) {
  // Store user message
  await fetch("/api/v1/sessions/{sessionId}/messages", {
    method: "POST",
    headers: { "X-API-Key": apiKey },
    body: JSON.stringify({
      sender: "USER",
      content: message,
      retrievedContext: null, // No context for user messages
    }),
  });

  // Call your RAG engine (separate service)
  const ragResponse = await fetch("https://your-rag-engine.com/query", {
    method: "POST",
    body: JSON.stringify({
      query: message,
      sessionId: sessionId,
    }),
  });

  const { answer, sources } = await ragResponse.json();

  // Store assistant response WITH context
  await fetch("/api/v1/sessions/{sessionId}/messages", {
    method: "POST",
    headers: { "X-API-Key": apiKey },
    body: JSON.stringify({
      sender: "ASSISTANT",
      content: answer,
      retrievedContext: sources, // Store what was retrieved
    }),
  });
}

// 2. Load chat history when user returns
async function loadChatHistory(sessionId) {
  const response = await fetch(
    `/api/v1/sessions/${sessionId}/messages?userId=user123`,
    {
      headers: { "X-API-Key": apiKey },
    }
  );

  const { content } = await response.json();

  // Display all messages in order
  content.forEach((msg) => {
    if (msg.sender === "USER") {
      displayUserMessage(msg.content);
    } else {
      displayAssistantMessage(msg.content, msg.retrievedContext);
    }
  });
}
```

---

## 🔍 Why Store RAG Context?

### Benefits:

1. **🔎 Transparency**: Show users what sources were used
2. **📊 Analytics**: Track which documents are most useful
3. **🐛 Debugging**: Understand why AI gave certain answers
4. **🎯 Improving RAG**: Analyze confidence scores over time
5. **📖 Citations**: Display source links to users
6. **🔄 Reprocessing**: Rerun queries with different parameters

### Example UI Display:

```
┌─────────────────────────────────────────┐
│ 🤖 Assistant                            │
│                                         │
│ The weather is sunny with a high of     │
│ 75°F.                                   │
│                                         │
│ ℹ️ Sources:                             │
│   • Weather API (95% confidence)        │
│   • Retrieved at 10:00 AM               │
│   • Temperature: 75°F                   │
│   • Condition: Sunny                    │
└─────────────────────────────────────────┘
```

---

## 🚀 Quick Start Summary

### Your Integration Checklist:

1. ✅ **Create Session** when user starts chatting
2. ✅ **Store USER message** when user types
3. ✅ **Call your RAG engine** (separate service/API)
4. ✅ **Store ASSISTANT response** with `retrievedContext`
5. ✅ **Load history** when user returns to session

### What You DON'T Need to Build:

- ❌ Vector database
- ❌ OpenAI integration
- ❌ Document embedding
- ❌ RAG engine

**This microservice is just the storage layer!** 📦

---

## 📚 Related Documentation

- **[API Examples](docs/API_EXAMPLES.md)** - Complete cURL examples
- **[Docker Guide](docs/DOCKER.md)** - Setup instructions
- **[FRD](docs/FRD.MD)** - Full requirements

---

**Questions? Check the Swagger UI at http://localhost:8080/swagger-ui.html**
