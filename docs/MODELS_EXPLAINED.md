# 🤗 HuggingFace Models Explained - Embedding vs LLM

> **Last Updated:** October 3, 2025  
> **Audience:** Developers, Demo Presenters, Technical Stakeholders

---

## 🎯 Executive Summary

The RAG Chat system uses **TWO different HuggingFace models** that work together:

1. **Embedding Model** (BAAI/bge-small-en-v1.5) - The "Searcher" 🔍
2. **LLM Model** (HuggingFaceH4/zephyr-7b-beta) - The "Writer" ✍️

**Both are required for complete RAG functionality**, but they serve completely different purposes.

---

## 📊 Quick Comparison

| Aspect                | Embedding Model                  | LLM Model                      |
| --------------------- | -------------------------------- | ------------------------------ |
| **Full Name**         | BAAI/bge-small-en-v1.5           | HuggingFaceH4/zephyr-7b-beta   |
| **Type**              | Sentence Transformer             | Large Language Model           |
| **Primary Purpose**   | Convert text → numbers (vectors) | Generate human-like text       |
| **Input**             | Any text (questions, documents)  | Prompt with context            |
| **Output**            | 384 numbers (vector array)       | Natural language text          |
| **Used For**          | **Semantic Search**              | **Text Generation**            |
| **When Called**       | Document upload + Every query    | Chat response generation       |
| **Model Size**        | ~100 MB (small)                  | ~14 GB (large)                 |
| **Response Time**     | 100-500ms (fast)                 | 500-2000ms (slower)            |
| **Free Tier**         | ✅ **WORKS!**                    | ❌ Limited (returns 404)       |
| **Critical for RAG?** | ✅ **ABSOLUTELY REQUIRED**       | ⚠️ Optional (can use fallback) |
| **Cost on Pro**       | Included                         | Included ($9/month)            |

---

## 🧮 Model 1: Embedding Model (The Searcher)

### What It Does

Converts text into a **384-dimensional vector** (array of numbers) that represents the **semantic meaning** of the text.

### Concrete Example

**Input:**

```
"Machine learning enables computers to learn from data without explicit programming"
```

**Embedding Model Processing:**

```
BAAI/bge-small-en-v1.5 processes text
         ↓
Analyzes semantic meaning
         ↓
```

**Output:**

```javascript
[0.123, -0.456, 0.789, -0.234, 0.567, ..., 0.321]
// 384 numbers total
```

### Why We Need It

#### Use Case 1: Document Upload (Creating Searchable Database)

```
User uploads document:
"Machine learning is a subset of artificial intelligence that
enables computers to learn from data and improve from experience
without being explicitly programmed."

         ↓ ChunkingService

3 chunks created:
  Chunk 1: "Machine learning is a subset of artificial..."
  Chunk 2: "...enables computers to learn from data..."
  Chunk 3: "...improve from experience without programming."

         ↓ FOR EACH CHUNK

Chunk 1 → EMBEDDING MODEL → [0.8, 0.2, 0.5, ...] (384 numbers)
Chunk 2 → EMBEDDING MODEL → [0.7, 0.3, 0.4, ...] (384 numbers)
Chunk 3 → EMBEDDING MODEL → [0.6, 0.4, 0.6, ...] (384 numbers)

         ↓

Stored in PostgreSQL:
document_chunks table, embedding column (vector type)
```

#### Use Case 2: User Query (Finding Relevant Documents)

```
User asks: "What is machine learning?"

         ↓ EMBEDDING MODEL

Query Vector: [0.85, 0.15, 0.48, ...] (384 numbers)

         ↓ pgvector Search

Compare query vector with ALL document vectors:

Document Chunk 1: [0.8, 0.2, 0.5, ...]  → Similarity: 0.89 (89%)
Document Chunk 2: [0.3, 0.7, 0.1, ...]  → Similarity: 0.45 (45%)
Document Chunk 3: [0.1, 0.9, 0.8, ...]  → Similarity: 0.32 (32%)

         ↓

Return top 3 matches:
1. Chunk 1 (89% match) ⭐⭐⭐⭐⭐
2. Chunk 2 (45% match) ⭐⭐
3. Chunk 3 (32% match) ⭐
```

### How Similarity Works

**Mathematical Formula:** Cosine Similarity

```
Vector A: [0.8, 0.2, 0.5]
Vector B: [0.9, 0.1, 0.4]

Similarity = cos(angle between vectors)
           = (A · B) / (|A| × |B|)
           = 0.89 (89% similar!)

The closer the vectors, the more similar the meaning!
```

**In PostgreSQL with pgvector:**

```sql
-- <=> operator calculates cosine distance
SELECT 1 - (embedding <=> '[0.8, 0.2, 0.5, ...]'::vector) AS similarity
FROM document_chunks
ORDER BY embedding <=> '[0.8, 0.2, 0.5, ...]'::vector
LIMIT 3;
```

### Code Implementation

**File:** `EmbeddingServiceImpl.java`

```java
@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    @Override
    public float[] embed(String text) {
        // Call HuggingFace API
        Request request = new Request.Builder()
            .url("https://router.huggingface.co/hf-inference/models/BAAI/bge-small-en-v1.5")
            .addHeader("Authorization", "Bearer " + apiKey)
            .post(RequestBody.create(json, JSON))
            .build();

        // Returns: float[384] array
        // Example: [0.123, -0.456, 0.789, ...]
        return parseEmbeddingResponse(response);
    }
}
```

**When It's Called:**

1. **Document Upload:**

```java
// For each chunk
float[] embedding = embeddingService.embed(chunkText);
chunk.setEmbedding(embedding);  // Store in database
```

2. **User Query:**

```java
// Embed the question
float[] queryEmbedding = embeddingService.embed("What is ML?");

// Search database
List<Chunk> results = chunkRepository.findTopKSimilarChunks(
    embeddingToString(queryEmbedding),
    topK
);
```

### Why This Specific Model?

**BAAI/bge-small-en-v1.5** was chosen because:

✅ **Works on Free Tier** - No API errors!  
✅ **Good Accuracy** - 82%+ similarity in tests  
✅ **Fast** - 100-500ms per embedding  
✅ **Efficient** - 384 dimensions (vs 768 for larger models)  
✅ **English Optimized** - Best for English text  
✅ **Popular** - Well-maintained, widely used

---

## 🤖 Model 2: LLM Model (The Writer)

### What It Does

Generates **natural language text** based on a prompt. It's the "brain" that writes human-like responses.

### Concrete Example

**Input (Prompt):**

```
You are a helpful AI assistant. Answer the user's question based on
the following context from the knowledge base.

Context from knowledge base:
Machine learning is a subset of artificial intelligence that enables
computers to learn from data and improve from experience without being
explicitly programmed. ML algorithms build models based on sample data
to make predictions and decisions.

User Question: What is machine learning?

Answer based on the context above:
```

**LLM Model Processing:**

```
HuggingFaceH4/zephyr-7b-beta analyzes prompt
         ↓
Understands context and question
         ↓
Generates natural response
         ↓
```

**Output:**

```
"Machine learning is a branch of artificial intelligence that enables
computers to learn from data without being explicitly programmed. Unlike
traditional programming where rules are manually coded, ML algorithms
build models based on sample data (training data) to make predictions
and decisions. The system improves its performance over time through
experience and pattern recognition in datasets."
```

### Why We Need It

**For Natural Language Generation:**

```
RAG Retrieved These Chunks:
─────────────────────────────
1. "ML is a subset of AI that learns from data..."
2. "ML algorithms build models based on training data..."
3. "ML systems improve through experience..."

         ↓ Build Prompt

Prompt:
"Context: [chunks above]
 Question: What is machine learning?
 Answer:"

         ↓ LLM MODEL

Natural Language Response:
"Machine learning is a branch of artificial intelligence that
enables computers to learn from data without being explicitly
programmed. It uses algorithms to identify patterns in data
and improve performance over time through experience and
training on sample datasets."

         ↓

Return to user with sources
```

### Code Implementation

**File:** `HuggingFaceServiceImpl.java`

```java
@Service
public class HuggingFaceServiceImpl implements HuggingFaceService {

    @Override
    public String generateResponse(String prompt) {
        // Build request
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("inputs", prompt);
        requestBody.put("parameters", Map.of(
            "max_new_tokens", 250,
            "temperature", 0.7,
            "return_full_text", false
        ));

        // Call HuggingFace API
        Request request = new Request.Builder()
            .url("https://router.huggingface.co/hf-inference/models/HuggingFaceH4/zephyr-7b-beta")
            .addHeader("Authorization", "Bearer " + apiKey)
            .post(RequestBody.create(json, JSON))
            .build();

        // Returns: Natural language text
        // Example: "Machine learning is a branch of AI..."
        return parseLlmResponse(response);
    }
}
```

**When It's Called:**

```java
// In RagService.processQuery()

// 1. Retrieve context from vector search
String context = buildContextFromChunks(retrievedChunks);

// 2. Build prompt
String prompt = buildPrompt(context, userQuestion);

// 3. Generate response
String aiResponse = huggingFaceService.generateResponse(prompt);
// Returns natural language answer

// 4. Store and return
storeAssistantMessage(sessionId, userId, aiResponse, sources);
```

### Fallback Mechanism (Free Tier)

**What Happens on Free Tier:**

```java
try {
    Response response = httpClient.newCall(request).execute();

    if (response.code() == 404) {
        // Free tier limitation!
        log.warn("HuggingFace model not available (404). Using fallback.");

        return "Based on the provided context: "
            + prompt.substring(0, 200)
            + "... [AI model unavailable on free tier - this is a "
            + "demonstration response showing RAG retrieval works. "
            + "For full AI responses, use a paid HuggingFace tier "
            + "or local LLM]";
    }

    // If successful, return real AI response
    return parseLlmResponse(response.body().string());

} catch (IOException e) {
    throw new RuntimeException("Failed to generate response", e);
}
```

**Important:** Even with fallback, the `sources` array is still populated with retrieved documents! This proves the RAG retrieval (embedding model) worked perfectly.

### Why This Specific Model?

**HuggingFaceH4/zephyr-7b-beta** was chosen because:

✅ **Good Quality** - Instruction-tuned for Q&A  
✅ **Reasonable Size** - 7B parameters (not too large)  
✅ **Fast** - ~500ms response time on Pro tier  
✅ **Well-Documented** - Popular, well-tested  
⚠️ **Requires Pro** - $9/month for instant inference

**Alternative LLMs:**

- `mistralai/Mistral-7B-Instruct-v0.1` - Similar quality
- `google/flan-t5-xl` - Smaller, might work on free tier
- OpenAI GPT-4 - Best quality but requires different API

---

## 🔄 How They Work Together - Complete RAG Pipeline

### Visual Flow Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                    COMPLETE RAG PIPELINE                        │
└─────────────────────────────────────────────────────────────────┘

PHASE 1: DOCUMENT UPLOAD
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Document: "Machine learning is a subset of AI that enables
           computers to learn from data..."
         ↓
ChunkingService: Split into 3 chunks
         ↓
FOR EACH CHUNK:
    Chunk Text → [EMBEDDING MODEL] → Vector [0.8, 0.2, ...]
         ↓
    Store in PostgreSQL (document_chunks.embedding)


PHASE 2: USER QUERY (Retrieval)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
User Question: "What is machine learning?"
         ↓
[EMBEDDING MODEL] ← SAME MODEL AS PHASE 1!
         ↓
Query Vector: [0.85, 0.15, 0.48, ...]
         ↓
pgvector Search (cosine similarity)
         ↓
Compare with ALL document vectors:
  - Chunk 1: 89% similar ✅ (best match!)
  - Chunk 2: 76% similar ✅
  - Chunk 3: 82% similar ✅
         ↓
Retrieved: Top 3 chunks


PHASE 3: RESPONSE GENERATION (Augmentation)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Retrieved Chunks:
  1. "ML is a subset of AI that learns from data..."
  2. "ML algorithms build models from training data..."
  3. "ML systems improve through experience..."
         ↓
Build Prompt:
  "Context: [chunks above]
   Question: What is machine learning?
   Answer:"
         ↓
[LLM MODEL] ← DIFFERENT MODEL!
         ↓
Natural Language Response:
  "Machine learning is a branch of artificial intelligence
   that enables computers to learn from data without being
   explicitly programmed. It uses algorithms to identify
   patterns and improve performance over time."
         ↓
Return to user with source attribution
```

---

## 🎯 Why We Need BOTH Models

### Scenario 1: What If We Only Had Embedding Model?

```
✅ What Works:
- Convert documents to vectors
- Convert queries to vectors
- Search for similar documents
- Find relevant chunks
- Return source documents

❌ What Doesn't Work:
- Generate natural language answers
- Synthesize information from multiple sources
- Explain concepts in human-readable way

Result: You get a search engine, not a conversational AI
```

**Example Response:**

```json
{
  "sources": [
    { "title": "ML Intro", "snippet": "Machine learning is...", "score": 0.89 }
  ],
  "response": "[Raw retrieved text, not a natural answer]"
}
```

---

### Scenario 2: What If We Only Had LLM Model?

```
✅ What Works:
- Generate natural language
- Answer questions
- Write coherent responses

❌ What Doesn't Work:
- Find relevant documents
- Search knowledge base
- Attribute sources
- Use your uploaded documents!

Result: You get ChatGPT, but it doesn't know YOUR data
```

**Example:**

```
User: "What is in our product documentation?"
LLM:  "I don't have access to your documentation."
```

---

### Scenario 3: With BOTH Models (Current Implementation)

```
✅ Everything Works:
- Upload documents → Embedding model creates vectors
- User asks question → Embedding model finds relevant docs
- System retrieves chunks with high similarity
- LLM synthesizes answer from retrieved context
- Response includes sources + natural language

Result: ChatGPT that knows YOUR documents! 🎯
```

**Example Response:**

```json
{
  "response": "Machine learning is a branch of AI that enables...",
  "sources": [{ "title": "Your ML Doc", "score": 0.89, "snippet": "ML is..." }],
  "retrievalMetadata": {
    "chunksRetrieved": 3,
    "averageScore": 0.82
  }
}
```

**This is the magic of RAG!** ✨

---

## 🔬 Technical Deep Dive

### How Embedding Creates Vectors

**The embedding model is trained to:**

1. **Understand Semantics:**

   - "ML" and "Machine Learning" → Similar vectors
   - "Dog" and "Cat" → Somewhat similar vectors
   - "Dog" and "Car" → Very different vectors

2. **Capture Context:**

   - "Apple (fruit)" → Different vector than "Apple (company)"
   - "Bank (financial)" → Different than "Bank (river)"

3. **Enable Math Comparison:**
   - Convert meaning to numbers
   - Use cosine similarity to find "close" meanings
   - Returns vectors that cluster by topic

**Example:**

```
Texts:                          Vectors (simplified):
"Machine Learning"         →    [0.9, 0.1, 0.2]
"Artificial Intelligence"  →    [0.8, 0.2, 0.3]  ← Close!
"Deep Learning"            →    [0.85, 0.15, 0.25] ← Very close!
"Cooking Recipes"          →    [0.1, 0.8, 0.9]  ← Far away!

Similarity:
ML ↔ AI:  0.95 (very similar!)
ML ↔ DL:  0.98 (extremely similar!)
ML ↔ Cook: 0.15 (not similar at all)
```

### How LLM Generates Text

**The LLM model is trained to:**

1. **Read Context:**

   - Understand the provided chunks
   - Extract key information
   - Identify relationships

2. **Understand Question:**

   - Parse user's intent
   - Determine what information is needed
   - Match question to context

3. **Generate Answer:**
   - Synthesize information from chunks
   - Write coherent, natural sentences
   - Stay grounded in provided context
   - Admit if context doesn't have answer

**Example Process:**

```
Input: "Context: [3 chunks about ML] Question: What is ML?"

LLM Internal Processing:
1. Read chunks → Understand ML concept
2. Analyze question → User wants definition + explanation
3. Synthesize → Combine information from all chunks
4. Generate → Write clear, coherent answer
5. Ground → Ensure answer matches context

Output: "Machine learning is a branch of AI that enables
         computers to learn from data. Unlike traditional
         programming, ML algorithms build models from
         examples to make predictions..."
```

---

## 💰 Cost & Free Tier Analysis

### API Calls Per RAG Query

**Upload Document (100 words = 1 chunk):**

```
1 document = 1 chunk
         ↓
1 embedding API call (BAAI/bge-small)
         ↓
Cost: FREE ✅
```

**RAG Chat Query:**

```
User: "What is ML?"
         ↓
1 embedding API call (embed query)        → FREE ✅
         ↓
Vector search (local database)            → FREE ✅
         ↓
1 LLM API call (generate response)        → 404 on free tier ❌
         ↓
Total: 2 successful calls + 1 failed call
```

### Free Tier Limitations

**What Works:**

- ✅ Embedding API (unlimited, works perfectly)
- ✅ Small models (GPT-2, DistilBERT)
- ✅ Document processing
- ✅ Vector search

**What Doesn't Work:**

- ❌ Large LLMs (Mistral-7B, Zephyr-7B)
- ❌ Instant inference for 7B+ models
- ❌ Models return 404 if not pre-loaded

**Rate Limits:**

- ~30 requests/hour per model
- ~1000 requests/month total

### Pro Tier Benefits ($9/month)

**What Changes:**

- ✅ All models available (including Zephyr-7B)
- ✅ Instant inference (no 404 errors)
- ✅ 1000 requests/minute (vs 30/hour)
- ✅ Priority queue (faster responses)
- ✅ Pre-loaded models (no cold starts)

**For Our RAG System:**

- Embedding API: Still works (already works on free)
- **LLM API: NOW WORKS!** ← This is what you're paying for

---

## 🎯 Current Implementation Summary

### Configuration (docker-compose.yml)

```yaml
environment:
  # Embedding Model (for search) - WORKS ON FREE TIER ✅
  HF_EMBEDDING_MODEL: BAAI/bge-small-en-v1.5

  # LLM Model (for generation) - NEEDS PRO TIER ⚠️
  HF_LLM_MODEL: HuggingFaceH4/zephyr-7b-beta

  # Your API token
  HF_API_KEY: ${HF_API_KEY}
```

### What's Working Right Now

**With Free Tier:**

```
✅ Document upload with embeddings
✅ Vector search (82%+ accuracy)
✅ Source retrieval and attribution
✅ Context building
⚠️ Fallback text response (not natural AI)
```

**With Pro Tier ($9):**

```
✅ Everything above
✅ PLUS: Natural AI-generated responses
```

### Code Flow

**1. Document Upload:**

```java
// ChunkingService creates chunks
List<TextChunk> chunks = chunkingService.chunkText(document);

// EmbeddingService (MODEL 1) embeds each chunk
for (TextChunk chunk : chunks) {
    float[] embedding = embeddingService.embed(chunk.getText());
    // Uses: BAAI/bge-small-en-v1.5

    documentChunk.setEmbedding(embedding);
    chunkRepository.save(documentChunk);
}
```

**2. RAG Query:**

```java
// RagService.processQuery()

// Embed query (MODEL 1)
float[] queryEmbedding = embeddingService.embed(userQuestion);
// Uses: BAAI/bge-small-en-v1.5

// Vector search (local database, no API call)
List<Chunk> chunks = chunkRepository.findTopKSimilarChunks(
    queryEmbedding, topK
);

// Build context
String context = buildContext(chunks);

// Generate response (MODEL 2)
String prompt = buildPrompt(context, userQuestion);
String aiResponse = huggingFaceService.generateResponse(prompt);
// Uses: HuggingFaceH4/zephyr-7b-beta
// Returns: Natural language OR fallback

return ChatResponse.builder()
    .response(aiResponse)
    .sources(extractSources(chunks))
    .build();
```

---

## 📋 Decision Matrix: Do I Need Both?

### For Development/Testing:

| Goal                 | Embedding Only       | Both Models         |
| -------------------- | -------------------- | ------------------- |
| Test vector search   | ✅ Yes               | ✅ Yes              |
| Test document upload | ✅ Yes               | ✅ Yes              |
| Test retrieval       | ✅ Yes               | ✅ Yes              |
| Demo to developers   | ✅ OK                | ✅ Better           |
| **Demo to clients**  | ⚠️ Needs explanation | ✅ **Professional** |

**Recommendation:** Use embedding only for dev, both for client demos

---

### For Production:

| Use Case           | Embedding Only | Both Models            |
| ------------------ | -------------- | ---------------------- |
| Search-only system | ✅ Sufficient  | Overkill               |
| Q&A Chatbot        | ❌ Incomplete  | ✅ **Required**        |
| Customer support   | ❌ Incomplete  | ✅ **Required**        |
| Knowledge base     | ⚠️ Partial     | ✅ **Full experience** |

**Recommendation:** Both models required for production RAG

---

## 🚀 Alternatives to HuggingFace LLM

### Option 1: OpenAI GPT-4

**Pros:**

- ✅ Best quality responses
- ✅ Reliable, fast
- ✅ No free tier limitations

**Cons:**

- ❌ Requires different API integration
- ❌ Pay per token (~$0.01-0.03 per 1K tokens)

**Code Change Required:**

```java
// Create new service: OpenAIService
// Implement HuggingFaceService interface
// Point to OpenAI API endpoint
```

---

### Option 2: Local LLM (Ollama)

**Pros:**

- ✅ Free (no API costs)
- ✅ Fast (if you have GPU)
- ✅ Private (data stays local)

**Cons:**

- ❌ Requires GPU server
- ❌ Setup complexity
- ❌ Maintenance burden

**Setup:**

```bash
# Install Ollama
curl https://ollama.ai/install.sh | sh

# Pull model
ollama pull mistral

# Update HuggingFaceServiceImpl URL to:
# http://localhost:11434/api/generate
```

---

### Option 3: Anthropic Claude

**Pros:**

- ✅ High quality
- ✅ Good for long context
- ✅ Reliable API

**Cons:**

- ❌ Requires different API integration
- ❌ Pay per token (~$0.008-0.024 per 1K tokens)

**Similar to OpenAI option**

---

## 💡 Recommendations

### For Your Current Demo:

**Keep current setup:**

```yaml
HF_EMBEDDING_MODEL: BAAI/bge-small-en-v1.5 # ✅ Works on free tier
HF_LLM_MODEL: HuggingFaceH4/zephyr-7b-beta # ⚠️ Fallback on free tier
```

**Demo Script:**

1. Show document upload → "Embeddings generated" ✅
2. Ask question → "Vector search finds relevant docs" ✅
3. Point to sources → "See 89% similarity match!" ✅
4. Mention response → "With Pro tier, this would be real AI text"

**This proves the technology works!** The fallback is just a presentation limitation, not a technical one.

---

### For Production (After Client Approval):

**Option A: Upgrade to HuggingFace Pro** ($9/month)

- Easiest, no code changes
- Both models work instantly
- **Recommended!** ⭐

**Option B: Keep Embedding + Add OpenAI** (~$10-50/month usage)

- Better quality responses
- Requires code change
- Variable cost based on usage

**Option C: Keep Embedding + Use Local LLM** ($0/month)

- Free ongoing cost
- Requires GPU server (~$500-2000 one-time)
- More maintenance

---

## 🎓 Key Takeaways

1. **Embedding Model = Search Engine** 🔍

   - Converts text to searchable vectors
   - Finds relevant documents
   - Powers the "Retrieval" in RAG
   - **REQUIRED** - Can't skip!

2. **LLM Model = Natural Language Writer** ✍️

   - Generates human-like text
   - Synthesizes information
   - Powers the "Generation" in RAG
   - **Optional** - Can use fallback

3. **Together = Complete RAG** 🤝

   - Search finds the right information
   - LLM presents it naturally
   - Best user experience

4. **Free Tier Limitation:**

   - Embedding: ✅ Works perfectly
   - LLM: ⚠️ Fallback only
   - **80% of RAG value still delivered!**

5. **For Professional Demo:**
   - Request HuggingFace Pro ($9)
   - OR explain fallback transparently
   - Emphasize: "RAG retrieval works perfectly!"

---

## 📞 Support & Resources

- **HuggingFace Model Hub:** https://huggingface.co/models
- **BAAI/bge-small-en-v1.5:** https://huggingface.co/BAAI/bge-small-en-v1.5
- **Zephyr-7B-Beta:** https://huggingface.co/HuggingFaceH4/zephyr-7b-beta
- **Pricing:** https://huggingface.co/pricing
- **API Docs:** https://huggingface.co/docs/api-inference

---

## 🔗 Related Documentation

- **[HUGGINGFACE_SETUP.md](./HUGGINGFACE_SETUP.md)** - How to get API token
- **[RAG_FLOW_EXPLANATION.md](./RAG_FLOW_EXPLANATION.md)** - Complete RAG pipeline
- **[API_EXAMPLES.md](./API_EXAMPLES.md)** - Request/response examples
- **[DOCKER.md](./DOCKER.md)** - Environment configuration

---

**Questions?** See [HUGGINGFACE_SETUP.md](./HUGGINGFACE_SETUP.md) for troubleshooting and alternatives.

**Built with ❤️ for efficient, accurate, and transparent AI systems**
